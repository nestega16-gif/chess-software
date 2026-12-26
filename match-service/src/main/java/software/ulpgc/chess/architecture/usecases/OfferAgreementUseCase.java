package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.ports.MatchRepository;

public class OfferAgreementUseCase implements UseCase<OfferAgreementUseCase.Input, MatchActionResult> {
    private final MatchRepository repository;

    public OfferAgreementUseCase(MatchRepository repository) {
        this.repository = repository;
    }

    public interface Input { String matchId(); Player player(); }

    @Override
    public MatchActionResult execute(Input input) {
        synchronized (repository) {
            return repository.find(input.matchId())
                    .map(match -> offer(match, input.player()))
                    .orElse(MatchActionResult.MATCH_NOT_FOUND);
        }
    }

    private MatchActionResult offer(Match match, Player player) {
        if (!match.isPlayedBy(player)) return MatchActionResult.NOT_A_PLAYER;
        if (match.hasEnded()) return MatchActionResult.ALREADY_FINISHED;
        if (match.hasAgreementOffer()) return MatchActionResult.ALREADY_OFFERED;
        repository.update(match.withAgreementOfferFrom(match.colorOf(player)));
        return MatchActionResult.SUCCESS;
    }
}
