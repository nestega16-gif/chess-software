package software.ulpgc.chess.architecture.usecases;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.Infrastructure.adapters.PgnGameSerializer;
import software.ulpgc.chess.Infrastructure.persistence.InMemoryGameRepository;
import software.ulpgc.chess.Infrastructure.persistence.InMemoryFinishedGameRepository;
import software.ulpgc.chess.Infrastructure.adapters.PgnGameDeserializer;
import software.ulpgc.chess.architecture.domain.MoveExecutor;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.PlayedMove;

import java.util.Map;
import java.util.Optional;

import static software.ulpgc.chess.architecture.fixtures.Moves.move;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Consultas de partidas")
class ShowGamesUseCasesTest {

    private final InMemoryGameRepository activeGames = new InMemoryGameRepository(new PgnGameSerializer());
    private final InMemoryFinishedGameRepository finishedGames = new InMemoryFinishedGameRepository(new PgnGameSerializer(), new PgnGameDeserializer());
    private final Game finishedGame = new MoveExecutor(Game.initialGame()).execute(new PlayedMove(move("e2", "e4"), Optional.empty()));

    @Nested
    @DisplayName("ShowGameUseCase")
    class ShowGame {

        private final ShowGameUseCase showGame = new ShowGameUseCase(activeGames, finishedGames);

        @Test
        @DisplayName("devuelve una partida activa")
        void active_game() {
            activeGames.add("match-1", Game.initialGame());

            assertEquals(Optional.of(Game.initialGame()), showGame.execute("match-1"));
        }

        @Test
        @DisplayName("devuelve una partida terminada")
        void finished_game() {
            finishedGames.add("match-2", finishedGame);

            assertEquals(Optional.of(finishedGame), showGame.execute("match-2"));
        }

        @Test
        @DisplayName("la partida no existe")
        void missing_game() {
            assertEquals(Optional.empty(), showGame.execute("missing"));
        }
    }

    @Nested
    @DisplayName("ShowAllGamesUseCase")
    class ShowAllGames {

        @Test
        @DisplayName("junta las activas y las terminadas")
        void all_games() {
            activeGames.add("match-1", Game.initialGame());
            finishedGames.add("match-2", finishedGame);

            assertEquals(Map.of("match-1", Game.initialGame(), "match-2", finishedGame),
                    new ShowAllGamesUseCase(activeGames, finishedGames).execute(null));
        }
    }

    @Nested
    @DisplayName("ShowPositionUseCase")
    class ShowPosition {

        private final ShowPositionUseCase showPosition = new ShowPositionUseCase(activeGames);

        @Test
        @DisplayName("devuelve la posición de una partida activa")
        void active_game() {
            activeGames.add("match-1", Game.initialGame());

            assertEquals(Optional.of(Game.initialGame().position()), showPosition.execute("match-1"));
        }

        @Test
        @DisplayName("una partida terminada no tiene posición")
        void finished_game() {
            finishedGames.add("match-2", finishedGame);

            assertEquals(Optional.empty(), showPosition.execute("match-2"));
        }
    }
}
