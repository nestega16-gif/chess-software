package software.ulpgc.chess.architecture.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Match")
class MatchTest {

    private final Instant start = Instant.parse("2026-12-26T17:00:00Z");
    private final Match match = Match.initial("match-1", start, new Player("ana"), new Player("luis"), Duration.ofMinutes(5));

    @Test
    @DisplayName("la oferta de tablas sigue en pie cuando mueve quien la hizo")
    void offer_survives_own_move() {
        assertTrue(match.withAgreementOfferFrom(Color.White).afterMove(start.plusSeconds(5)).hasAgreementOfferFrom(Color.White));
    }

    @Test
    @DisplayName("la oferta de tablas caduca cuando mueve el rival")
    void offer_lapses_when_rival_moves() {
        assertFalse(match.withAgreementOfferFrom(Color.Black).afterMove(start.plusSeconds(5)).hasAgreementOffer());
    }

    @Test
    @DisplayName("al terminar no queda ninguna oferta pendiente")
    void no_offer_after_finishing() {
        Match finished = match.withAgreementOfferFrom(Color.White).finishedWith(new Outcome(Termination.RESIGNATION, Optional.of(Color.White)));

        assertFalse(finished.hasAgreementOffer());
    }
}
