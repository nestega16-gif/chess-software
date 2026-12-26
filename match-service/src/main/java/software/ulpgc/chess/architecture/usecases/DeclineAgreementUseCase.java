package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.ports.MatchRepository;

public class DeclineAgreementUseCase implements UseCase<DeclineAgreementUseCase.Input, MatchActionResult> {
    private final MatchRepository repository;

    public DeclineAgreementUseCase(MatchRepository repository) {
        this.repository = repository;
    }

    public interface Input { String matchId(); Player player(); }

    @Override
    public MatchActionResult execute(Input input) {
        synchronized (repository) {
            return repository.find(input.matchId())
                    .map(match -> decline(match, input.player()))
                    .orElse(MatchActionResult.MATCH_NOT_FOUND);
        }
    }

    private MatchActionResult decline(Match match, Player player) {
        if (!match.isPlayedBy(player)) return MatchActionResult.NOT_A_PLAYER;
        if (match.hasEnded()) return MatchActionResult.ALREADY_FINISHED;
        if (!isOfferedByRival(match, player)) return MatchActionResult.NO_OFFER;
        repository.update(match.withoutAgreementOffer());
        return MatchActionResult.SUCCESS;
    }

    private boolean isOfferedByRival(Match match, Player player) {
        return match.hasAgreementOfferFrom(match.colorOf(player).opposite());
    }
}
