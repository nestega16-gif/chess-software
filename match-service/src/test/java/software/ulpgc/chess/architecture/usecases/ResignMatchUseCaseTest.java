package software.ulpgc.chess.architecture.usecases;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.fixtures.GameGatewaySpy;
import software.ulpgc.chess.architecture.fixtures.InMemoryMatches;
import software.ulpgc.chess.architecture.model.Color;
import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.Outcome;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Termination;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ResignMatchUseCase")
class ResignMatchUseCaseTest {

    private record Input(String matchId, Player player) implements ResignMatchUseCase.Input {}

    private final InMemoryMatches matches = new InMemoryMatches();
    private final GameGatewaySpy games = new GameGatewaySpy();
    private final ResignMatchUseCase resignMatch = new ResignMatchUseCase(matches, games);
    private final Player ana = new Player("ana");
    private final Player luis = new Player("luis");
    private final Match initial = Match.initial("match-1", Instant.now(), ana, luis, Duration.ofMinutes(5));

    @BeforeEach
    void createMatch() {
        matches.add(initial);
    }

    private Match saved() {
        return matches.find("match-1").orElseThrow();
    }

    @Test
    @DisplayName("si se rinden las blancas, ganan las negras y se cierra la partida en game-service")
    void white_resigns() {
        assertEquals(MatchActionResult.SUCCESS, resignMatch.execute(new Input("match-1", ana)));
        assertEquals(Optional.of(new Outcome(Termination.RESIGNATION, Optional.of(Color.Black))), saved().outcome());
        assertEquals(List.of("match-1"), games.finishedGames());
    }

    @Test
    @DisplayName("se puede rendir también quien no tiene el turno")
    void black_resigns_out_of_turn() {
        resignMatch.execute(new Input("match-1", luis));

        assertEquals(Optional.of(Color.White), saved().winner());
    }

    @Test
    @DisplayName("si game-service falla, la partida sigue en juego para reintentarlo")
    void game_service_fails() {
        ResignMatchUseCase resignMatch = new ResignMatchUseCase(matches, new GameGatewaySpy() {
            @Override
            public void finish(String matchId) { throw new IllegalStateException("game-service no responde"); }
        });

        assertThrows(IllegalStateException.class, () -> resignMatch.execute(new Input("match-1", ana)));
        assertEquals(initial, saved());
    }

    @Test
    @DisplayName("quien no juega en la partida no puede hacerlo")
    void not_a_player() {
        assertEquals(MatchActionResult.NOT_A_PLAYER, resignMatch.execute(new Input("match-1", new Player("eva"))));
        assertEquals(initial, saved());
    }

    @Test
    @DisplayName("una partida terminada no cambia")
    void already_finished() {
        Match finished = initial.finishedWith(new Outcome(Termination.CHECKMATE, Optional.of(Color.White)));
        matches.update(finished);

        assertEquals(MatchActionResult.ALREADY_FINISHED, resignMatch.execute(new Input("match-1", luis)));
        assertEquals(finished, saved());
    }

    @Test
    @DisplayName("la partida no existe")
    void match_not_found() {
        assertEquals(MatchActionResult.MATCH_NOT_FOUND, resignMatch.execute(new Input("missing", ana)));
    }
}
