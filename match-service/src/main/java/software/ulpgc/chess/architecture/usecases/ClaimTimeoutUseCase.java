package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.Color;
import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.Outcome;
import software.ulpgc.chess.architecture.model.Termination;
import software.ulpgc.chess.architecture.ports.GameGateway;
import software.ulpgc.chess.architecture.ports.MatchRepository;

import java.time.Instant;
import java.util.Optional;

public class ClaimTimeoutUseCase implements UseCase<String, MatchActionResult> {
    private final MatchRepository repository;
    private final GameGateway gameGateway;

    public ClaimTimeoutUseCase(MatchRepository repository, GameGateway gameGateway) {
        this.repository = repository;
        this.gameGateway = gameGateway;
    }

    @Override
    public MatchActionResult execute(String matchId) {
        synchronized (repository) {
            return repository.find(matchId)
                    .map(this::claim)
                    .orElse(MatchActionResult.MATCH_NOT_FOUND);
        }
    }

    private MatchActionResult claim(Match match) {
        if (match.hasEnded()) return MatchActionResult.ALREADY_FINISHED;
        if (!match.clock().isOutOfTime(Instant.now())) return MatchActionResult.TIME_REMAINING;
        gameGateway.finish(match.id());
        repository.update(match.finishedWith(timeoutOf(match.clock().activeColor())));
        return MatchActionResult.SUCCESS;
    }

    private Outcome timeoutOf(Color loser) {
        return new Outcome(Termination.TIMEOUT, Optional.of(loser.opposite()));
    }
}
