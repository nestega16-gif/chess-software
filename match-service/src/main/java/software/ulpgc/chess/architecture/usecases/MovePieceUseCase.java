package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.Color;
import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.Outcome;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Termination;
import software.ulpgc.chess.architecture.ports.GameGateway;
import software.ulpgc.chess.architecture.ports.GameGateway.MoveResult;
import software.ulpgc.chess.architecture.ports.MatchRepository;

import java.time.Instant;
import java.util.Optional;

public class MovePieceUseCase implements UseCase<MovePieceUseCase.Input, MovePieceUseCase.Output> {
    private final MatchRepository repository;
    private final GameGateway gameGateway;

    public MovePieceUseCase(MatchRepository repository, GameGateway gameGateway) {
        this.repository = repository;
        this.gameGateway = gameGateway;
    }

    public interface Input { String matchId(); Player player(); String move(); }

    public sealed interface Output {
        record Played(Match match) implements Output {}

        record MatchNotFound() implements Output {}

        record NotAPlayer() implements Output {}

        record AlreadyFinished() implements Output {}

        record OutOfTime() implements Output {}

        record IllegalMove() implements Output {}
    }

    @Override
    public Output execute(Input input) {
        synchronized (repository) {
            return repository.find(input.matchId())
                    .map(match -> play(match, input, Instant.now()))
                    .orElseGet(Output.MatchNotFound::new);
        }
    }

    private Output play(Match match, Input input, Instant now) {
        if (!match.isPlayedBy(input.player())) return new Output.NotAPlayer();
        if (match.hasEnded()) return new Output.AlreadyFinished();
        if (match.clock().isOutOfTime(now)) return new Output.OutOfTime();
        return play(match, input.move(), match.colorOf(input.player()), now);
    }

    private Output play(Match match, String move, Color color, Instant now) {
        return switch (gameGateway.move(match.id(), move, color)) {
            case MoveResult.Played played -> save(match.afterMove(now));
            case MoveResult.Finished finished -> save(match.afterMove(now).finishedWith(outcomeOf(finished.termination(), color)));
            case MoveResult.IllegalMove illegalMove -> new Output.IllegalMove();
        };
    }

    private Output save(Match match) {
        repository.update(match);
        return new Output.Played(match);
    }

    private Outcome outcomeOf(Termination termination, Color mover) {
        return new Outcome(termination, winnerOf(termination, mover));
    }

    private Optional<Color> winnerOf(Termination termination, Color mover) {
        return termination == Termination.CHECKMATE ? Optional.of(mover) : Optional.empty();
    }
}
