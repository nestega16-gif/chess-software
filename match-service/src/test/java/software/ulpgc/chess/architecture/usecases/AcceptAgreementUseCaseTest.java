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

@DisplayName("AcceptAgreementUseCase")
class AcceptAgreementUseCaseTest {

    private record Input(String matchId, Player player) implements AcceptAgreementUseCase.Input {}

    private final InMemoryMatches matches = new InMemoryMatches();
    private final GameGatewaySpy games = new GameGatewaySpy();
    private final AcceptAgreementUseCase acceptAgreement = new AcceptAgreementUseCase(matches, games);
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
    @DisplayName("si acepta el rival, la partida acaba en tablas y se cierra en game-service")
    void accepts() {
        matches.update(initial.withAgreementOfferFrom(Color.White));

        assertEquals(MatchActionResult.SUCCESS, acceptAgreement.execute(new Input("match-1", luis)));
        assertEquals(Optional.of(new Outcome(Termination.AGREEMENT, Optional.empty())), saved().outcome());
        assertEquals(List.of("match-1"), games.finishedGames());
    }

    @Test
    @DisplayName("nadie puede responder a su propia oferta")
    void own_offer() {
        matches.update(initial.withAgreementOfferFrom(Color.White));

        assertEquals(MatchActionResult.NO_OFFER, acceptAgreement.execute(new Input("match-1", ana)));
        assertTrue(saved().hasAgreementOfferFrom(Color.White));
    }

    @Test
    @DisplayName("no hay ninguna oferta pendiente")
    void no_offer() {
        assertEquals(MatchActionResult.NO_OFFER, acceptAgreement.execute(new Input("match-1", luis)));
        assertEquals(initial, saved());
    }

    @Test
    @DisplayName("quien no juega en la partida no puede hacerlo")
    void not_a_player() {
        assertEquals(MatchActionResult.NOT_A_PLAYER, acceptAgreement.execute(new Input("match-1", new Player("eva"))));
        assertEquals(initial, saved());
    }

    @Test
    @DisplayName("una partida terminada no cambia")
    void already_finished() {
        Match finished = initial.finishedWith(new Outcome(Termination.CHECKMATE, Optional.of(Color.White)));
        matches.update(finished);

        assertEquals(MatchActionResult.ALREADY_FINISHED, acceptAgreement.execute(new Input("match-1", luis)));
        assertEquals(finished, saved());
    }

    @Test
    @DisplayName("la partida no existe")
    void match_not_found() {
        assertEquals(MatchActionResult.MATCH_NOT_FOUND, acceptAgreement.execute(new Input("missing", ana)));
    }
}
