package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.Outcome;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Termination;
import software.ulpgc.chess.architecture.ports.GameGateway;
import software.ulpgc.chess.architecture.ports.MatchRepository;

import java.util.Optional;

public class AcceptAgreementUseCase implements UseCase<AcceptAgreementUseCase.Input, MatchActionResult> {
    private final MatchRepository repository;
    private final GameGateway gameGateway;

    public AcceptAgreementUseCase(MatchRepository repository, GameGateway gameGateway) {
        this.repository = repository;
        this.gameGateway = gameGateway;
    }

    public interface Input { String matchId(); Player player(); }

    @Override
    public MatchActionResult execute(Input input) {
        synchronized (repository) {
            return repository.find(input.matchId())
                    .map(match -> accept(match, input.player()))
                    .orElse(MatchActionResult.MATCH_NOT_FOUND);
        }
    }

    private MatchActionResult accept(Match match, Player player) {
        if (!match.isPlayedBy(player)) return MatchActionResult.NOT_A_PLAYER;
        if (match.hasEnded()) return MatchActionResult.ALREADY_FINISHED;
        if (!isOfferedByRival(match, player)) return MatchActionResult.NO_OFFER;
        gameGateway.finish(match.id());
        repository.update(match.finishedWith(new Outcome(Termination.AGREEMENT, Optional.empty())));
        return MatchActionResult.SUCCESS;
    }

    private boolean isOfferedByRival(Match match, Player player) {
        return match.hasAgreementOfferFrom(match.colorOf(player).opposite());
    }
}
