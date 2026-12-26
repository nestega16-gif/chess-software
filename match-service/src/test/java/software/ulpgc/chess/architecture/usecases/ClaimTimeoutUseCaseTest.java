package software.ulpgc.chess.architecture.usecases;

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

@DisplayName("ClaimTimeoutUseCase")
class ClaimTimeoutUseCaseTest {

    private final InMemoryMatches matches = new InMemoryMatches();
    private final GameGatewaySpy games = new GameGatewaySpy();
    private final ClaimTimeoutUseCase claimTimeout = new ClaimTimeoutUseCase(matches, games);

    private static Match startedAgo(Duration elapsed) {
        return Match.initial("match-1", Instant.now().minus(elapsed), new Player("ana"), new Player("luis"), Duration.ofMinutes(5));
    }

    private Match saved() {
        return matches.find("match-1").orElseThrow();
    }

    @Test
    @DisplayName("si a las blancas se les acaba el tiempo, ganan las negras y se cierra en game-service")
    void white_out_of_time() {
        matches.add(startedAgo(Duration.ofMinutes(6)));

        assertEquals(MatchActionResult.SUCCESS, claimTimeout.execute("match-1"));
        assertEquals(Optional.of(new Outcome(Termination.TIMEOUT, Optional.of(Color.Black))), saved().outcome());
        assertEquals(List.of("match-1"), games.finishedGames());
    }

    @Test
    @DisplayName("si a las negras se les acaba el tiempo, ganan las blancas")
    void black_out_of_time() {
        Match match = startedAgo(Duration.ofMinutes(6));
        matches.add(match.afterMove(match.start().plusSeconds(10)));

        assertEquals(MatchActionResult.SUCCESS, claimTimeout.execute("match-1"));
        assertEquals(Optional.of(new Outcome(Termination.TIMEOUT, Optional.of(Color.White))), saved().outcome());
    }

    @Test
    @DisplayName("si aún queda tiempo, la partida sigue aunque el frontend diga lo contrario")
    void time_remaining() {
        Match match = startedAgo(Duration.ofMinutes(4));
        matches.add(match);

        assertEquals(MatchActionResult.TIME_REMAINING, claimTimeout.execute("match-1"));
        assertEquals(match, saved());
        assertEquals(List.of(), games.finishedGames());
    }

    @Test
    @DisplayName("si avisan los dos frontends, el segundo no cambia nada")
    void claimed_twice() {
        matches.add(startedAgo(Duration.ofMinutes(6)));
        claimTimeout.execute("match-1");

        assertEquals(MatchActionResult.ALREADY_FINISHED, claimTimeout.execute("match-1"));
        assertEquals(List.of("match-1"), games.finishedGames());
    }

    @Test
    @DisplayName("la partida no existe")
    void match_not_found() {
        assertEquals(MatchActionResult.MATCH_NOT_FOUND, claimTimeout.execute("missing"));
    }
}
