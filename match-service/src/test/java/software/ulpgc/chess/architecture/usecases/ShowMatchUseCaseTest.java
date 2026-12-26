package software.ulpgc.chess.architecture.usecases;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.fixtures.InMemoryMatches;
import software.ulpgc.chess.architecture.model.Color;
import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.Outcome;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Termination;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ShowMatchUseCase")
class ShowMatchUseCaseTest {

    private final InMemoryMatches matches = new InMemoryMatches();
    private final ShowMatchUseCase showMatch = new ShowMatchUseCase(matches);

    private static Match match(String id) {
        return Match.initial(id, Instant.EPOCH, new Player("ana"), new Player("luis"), Duration.ofMinutes(5));
    }

    @Test
    @DisplayName("muestra la partida pedida y no otra")
    void requested_match() {
        matches.add(match("match-1"));
        matches.add(match("match-2"));

        assertEquals(Optional.of(match("match-2")), showMatch.execute("match-2"));
    }

    @Test
    @DisplayName("una partida terminada se puede seguir viendo, con su resultado")
    void finished_match() {
        Match finished = match("match-1").finishedWith(new Outcome(Termination.RESIGNATION, Optional.of(Color.Black)));
        matches.add(finished);

        assertEquals(Optional.of(finished), showMatch.execute("match-1"));
    }

    @Test
    @DisplayName("la partida no existe")
    void match_not_found() {
        assertEquals(Optional.empty(), showMatch.execute("missing"));
    }
}
