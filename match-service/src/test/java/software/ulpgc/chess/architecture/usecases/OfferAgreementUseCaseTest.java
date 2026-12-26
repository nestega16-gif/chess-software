package software.ulpgc.chess.architecture.usecases;

import org.junit.jupiter.api.BeforeEach;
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

@DisplayName("OfferAgreementUseCase")
class OfferAgreementUseCaseTest {

    private record Input(String matchId, Player player) implements OfferAgreementUseCase.Input {}

    private final InMemoryMatches matches = new InMemoryMatches();
    private final OfferAgreementUseCase offerAgreement = new OfferAgreementUseCase(matches);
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
    @DisplayName("la oferta queda pendiente a nombre de quien la hace, y la partida sigue en juego")
    void offers() {
        assertEquals(MatchActionResult.SUCCESS, offerAgreement.execute(new Input("match-1", luis)));
        assertTrue(saved().hasAgreementOfferFrom(Color.Black));
        assertFalse(saved().hasEnded());
    }

    @Test
    @DisplayName("no se puede ofrecer si ya hay una oferta pendiente, sea de quien sea")
    void already_offered() {
        offerAgreement.execute(new Input("match-1", ana));

        assertEquals(MatchActionResult.ALREADY_OFFERED, offerAgreement.execute(new Input("match-1", ana)));
        assertEquals(MatchActionResult.ALREADY_OFFERED, offerAgreement.execute(new Input("match-1", luis)));
        assertTrue(saved().hasAgreementOfferFrom(Color.White));
    }

    @Test
    @DisplayName("quien no juega en la partida no puede hacerlo")
    void not_a_player() {
        assertEquals(MatchActionResult.NOT_A_PLAYER, offerAgreement.execute(new Input("match-1", new Player("eva"))));
        assertEquals(initial, saved());
    }

    @Test
    @DisplayName("una partida terminada no cambia")
    void already_finished() {
        Match finished = initial.finishedWith(new Outcome(Termination.CHECKMATE, Optional.of(Color.White)));
        matches.update(finished);

        assertEquals(MatchActionResult.ALREADY_FINISHED, offerAgreement.execute(new Input("match-1", luis)));
        assertEquals(finished, saved());
    }

    @Test
    @DisplayName("la partida no existe")
    void match_not_found() {
        assertEquals(MatchActionResult.MATCH_NOT_FOUND, offerAgreement.execute(new Input("missing", ana)));
    }
}
