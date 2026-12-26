package software.ulpgc.chess.architecture.usecases;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import software.ulpgc.chess.architecture.fixtures.GameGatewaySpy;
import software.ulpgc.chess.architecture.fixtures.GameGatewaySpy.SentMove;
import software.ulpgc.chess.architecture.fixtures.InMemoryMatches;
import software.ulpgc.chess.architecture.model.Color;
import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.Outcome;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Termination;
import software.ulpgc.chess.architecture.ports.GameGateway;
import software.ulpgc.chess.architecture.ports.GameGateway.MoveResult;
import software.ulpgc.chess.architecture.usecases.MovePieceUseCase.Output;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.locks.LockSupport;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("MovePieceUseCase")
class MovePieceUseCaseTest {

    private record Input(String matchId, Player player, String move) implements MovePieceUseCase.Input {}

    private final InMemoryMatches matches = new InMemoryMatches();
    private final GameGatewaySpy games = new GameGatewaySpy();
    private final MovePieceUseCase movePiece = new MovePieceUseCase(matches, games);
    private final Player ana = new Player("ana");
    private final Player luis = new Player("luis");
    private final Match initial = Match.initial("match-1", Instant.now().minusSeconds(20), ana, luis, Duration.ofMinutes(5));

    @BeforeEach
    void createMatch() {
        matches.add(initial);
    }

    private Match saved() {
        return matches.find("match-1").orElseThrow();
    }

    @Nested
    @DisplayName("Jugada aceptada")
    class Accepted {

        @Test
        @DisplayName("envía a game-service la jugada tal cual, con el color de quien mueve")
        void sends_move_with_color() {
            movePiece.execute(new Input("match-1", ana, "e2e4"));
            movePiece.execute(new Input("match-1", luis, "e7e5"));

            assertEquals(List.of(new SentMove("match-1", "e2e4", Color.White), new SentMove("match-1", "e7e5", Color.Black)), games.sentMoves());
        }

        @Test
        @DisplayName("pasa el turno, sigue en juego y guarda la partida que devuelve")
        void saves_match() {
            Output output = movePiece.execute(new Input("match-1", ana, "e2e4"));

            assertEquals(new Output.Played(saved()), output);
            assertTrue(saved().clock().isBlackTurn());
            assertFalse(saved().hasEnded());
        }

        @Test
        @DisplayName("descuenta el tiempo gastado solo a quien mueve")
        void discounts_time() {
            movePiece.execute(new Input("match-1", ana, "e2e4"));

            assertTrue(saved().clock().white().compareTo(Duration.ofSeconds(280)) <= 0);
            assertEquals(Duration.ofMinutes(5), saved().clock().black());
        }

        @Test
        @DisplayName("lo que tarda game-service no se le descuenta a quien mueve")
        void does_not_discount_game_service_delay() {
            new MovePieceUseCase(matches, slowGateway()).execute(new Input("match-1", ana, "e2e4"));

            assertTrue(Duration.between(saved().clock().startOfTurn(), Instant.now()).compareTo(Duration.ofMillis(100)) >= 0);
        }

        private GameGateway slowGateway() {
            return new GameGatewaySpy() {
                @Override
                public MoveResult move(String matchId, String move, Color color) {
                    LockSupport.parkNanos(Duration.ofMillis(120).toNanos());
                    return super.move(matchId, move, color);
                }
            };
        }
    }

    @Nested
    @DisplayName("Jugada que termina la partida")
    class Finishing {

        @Test
        @DisplayName("si es jaque mate, gana quien ha movido")
        void checkmate() {
            games.willAnswer(new MoveResult.Finished(Termination.CHECKMATE));

            movePiece.execute(new Input("match-1", luis, "d8h4"));

            assertEquals(Optional.of(new Outcome(Termination.CHECKMATE, Optional.of(Color.Black))), saved().outcome());
        }

        @ParameterizedTest
        @EnumSource(value = Termination.class, names = {"STALEMATE", "THREEFOLD_REPETITION", "FIFTY_MOVE_RULE", "INSUFFICIENT_MATERIAL"})
        @DisplayName("si son tablas, no gana nadie")
        void draw(Termination termination) {
            games.willAnswer(new MoveResult.Finished(termination));

            movePiece.execute(new Input("match-1", ana, "g5g6"));

            assertEquals(Optional.of(new Outcome(termination, Optional.empty())), saved().outcome());
        }
    }

    @Test
    @DisplayName("si el rival se rinde mientras se procesa una jugada, no se pierde ninguna de las dos cosas")
    void resigning_during_a_move() throws InterruptedException {
        CountDownLatch moving = new CountDownLatch(1);
        GameGateway slowGateway = new GameGatewaySpy() {
            @Override
            public MoveResult move(String matchId, String move, Color color) {
                moving.countDown();
                LockSupport.parkNanos(Duration.ofMillis(100).toNanos());
                return super.move(matchId, move, color);
            }
        };
        Thread mover = Thread.ofVirtual().start(() -> new MovePieceUseCase(matches, slowGateway).execute(new Input("match-1", ana, "e2e4")));
        moving.await();

        new ResignMatchUseCase(matches, slowGateway).execute(new ResignInput("match-1", luis));
        mover.join();

        assertTrue(saved().hasEnded());
        assertTrue(saved().clock().isBlackTurn());
    }

    private record ResignInput(String matchId, Player player) implements ResignMatchUseCase.Input {}

    @Nested
    @DisplayName("Jugada rechazada: la partida no cambia")
    class Rejected {

        @Test
        @DisplayName("si game-service dice que es ilegal")
        void illegal_move() {
            games.willAnswer(new MoveResult.IllegalMove());

            assertEquals(new Output.IllegalMove(), movePiece.execute(new Input("match-1", ana, "e2e5")));
            assertEquals(initial, saved());
        }

        @Test
        @DisplayName("si quien mueve no juega en la partida, y ni siquiera se consulta a game-service")
        void not_a_player() {
            assertEquals(new Output.NotAPlayer(), movePiece.execute(new Input("match-1", new Player("eva"), "e2e4")));
            assertEquals(initial, saved());
            assertEquals(List.of(), games.sentMoves());
        }

        @Test
        @DisplayName("si la partida ya ha terminado, y ni siquiera se consulta a game-service")
        void already_finished() {
            Match finished = initial.finishedWith(new Outcome(Termination.RESIGNATION, Optional.of(Color.Black)));
            matches.update(finished);

            assertEquals(new Output.AlreadyFinished(), movePiece.execute(new Input("match-1", ana, "e2e4")));
            assertEquals(finished, saved());
            assertEquals(List.of(), games.sentMoves());
        }

        @Test
        @DisplayName("si a quien mueve se le ha acabado el tiempo, y ni siquiera se consulta a game-service")
        void out_of_time() {
            Match expired = Match.initial("match-1", Instant.now().minusSeconds(301), ana, luis, Duration.ofMinutes(5));
            matches.update(expired);

            assertEquals(new Output.OutOfTime(), movePiece.execute(new Input("match-1", ana, "e2e4")));
            assertEquals(expired, saved());
            assertEquals(List.of(), games.sentMoves());
        }

        @Test
        @DisplayName("si la partida no existe")
        void match_not_found() {
            assertEquals(new Output.MatchNotFound(), movePiece.execute(new Input("missing", ana, "e2e4")));
            assertEquals(List.of(), games.sentMoves());
        }
    }
}
