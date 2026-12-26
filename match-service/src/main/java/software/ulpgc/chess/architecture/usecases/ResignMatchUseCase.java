package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.Color;
import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.Outcome;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Termination;
import software.ulpgc.chess.architecture.ports.GameGateway;
import software.ulpgc.chess.architecture.ports.MatchRepository;

import java.util.Optional;

public class ResignMatchUseCase implements UseCase<ResignMatchUseCase.Input, MatchActionResult> {
    private final MatchRepository repository;
    private final GameGateway gameGateway;

    public ResignMatchUseCase(MatchRepository repository, GameGateway gameGateway) {
        this.repository = repository;
        this.gameGateway = gameGateway;
    }

    public interface Input { String matchId(); Player player(); }

    @Override
    public MatchActionResult execute(Input input) {
        synchronized (repository) {
            return repository.find(input.matchId())
                    .map(match -> resign(match, input.player()))
                    .orElse(MatchActionResult.MATCH_NOT_FOUND);
        }
    }

    private MatchActionResult resign(Match match, Player player) {
        if (!match.isPlayedBy(player)) return MatchActionResult.NOT_A_PLAYER;
        if (match.hasEnded()) return MatchActionResult.ALREADY_FINISHED;
        gameGateway.finish(match.id());
        repository.update(match.finishedWith(resignationOf(match.colorOf(player))));
        return MatchActionResult.SUCCESS;
    }

    private Outcome resignationOf(Color loser) {
        return new Outcome(Termination.RESIGNATION, Optional.of(loser.opposite()));
    }
}
