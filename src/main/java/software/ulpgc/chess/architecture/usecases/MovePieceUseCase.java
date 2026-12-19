package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.domain.MoveExecutor;
import software.ulpgc.chess.architecture.domain.MoveValidator;
import software.ulpgc.chess.architecture.model.Color;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.PlayedMove;
import software.ulpgc.chess.architecture.ports.ActiveGameRepository;

public class MovePieceUseCase implements UseCase<MovePieceUseCase.Input, MovePieceResult> {

    public interface Input { String gameId(); PlayedMove playedMove(); Color color(); }

    private final ActiveGameRepository repository;

    public MovePieceUseCase(ActiveGameRepository repository) {
        this.repository = repository;
    }

    @Override
    public synchronized MovePieceResult execute(Input input) {
        return repository.find(input.gameId())
                .map(game -> play(game, input))
                .orElseGet(MovePieceResult.GameNotFound::new);
    }

    private MovePieceResult play(Game game, Input input) {
        if (game.position().state().activeColor() != input.color()) return new MovePieceResult.NotYourTurn();
        if (isIllegal(game, input.playedMove())) return new MovePieceResult.IllegalMove();
        return save(input.gameId(), new MoveExecutor(game).execute(input.playedMove()));
    }

    private boolean isIllegal(Game game, PlayedMove playedMove) {
        return !new MoveValidator(game.position(), playedMove.promotionPiece()).isValid(playedMove.move());
    }

    private MovePieceResult save(String id, Game game) {
        repository.save(id, game);
        return new MovePieceResult.Played(game);
    }
}
