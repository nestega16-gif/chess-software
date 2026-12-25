package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.domain.CheckmateDetector;
import software.ulpgc.chess.architecture.domain.MoveExecutor;
import software.ulpgc.chess.architecture.domain.MoveValidator;
import software.ulpgc.chess.architecture.domain.SpecialEndingDetector;
import software.ulpgc.chess.architecture.model.Color;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.PlayedMove;
import software.ulpgc.chess.architecture.ports.GameRepository;
import software.ulpgc.chess.architecture.usecases.MovePieceResult.Ending;

public class MovePieceUseCase implements UseCase<MovePieceUseCase.Input, MovePieceResult> {

    public interface Input { String gameId(); PlayedMove playedMove(); Color color(); }

    private final GameRepository activeGames;

    public MovePieceUseCase(GameRepository activeGames) {
        this.activeGames = activeGames;
    }

    @Override
    public synchronized MovePieceResult execute(Input input) {
        return activeGames.find(input.gameId())
                .map(game -> play(game, input))
                .orElseGet(MovePieceResult.GameNotFound::new);
    }

    private MovePieceResult play(Game game, Input input) {
        if (isNotYourTurn(game, input.color()) || isIllegal(game, input.playedMove())) return new MovePieceResult.IllegalMove();
        return resultOf(input.gameId(), new MoveExecutor(game).execute(input.playedMove()));
    }

    private boolean isNotYourTurn(Game game, Color color) {
        return game.position().state().activeColor() != color;
    }

    private boolean isIllegal(Game game, PlayedMove playedMove) {
        return !new MoveValidator(game.position(), playedMove.promotionPiece()).isValid(playedMove.move());
    }

    private MovePieceResult resultOf(String id, Game game) {
        activeGames.update(id, game);
        return resultOf(game);
    }

    private MovePieceResult resultOf(Game game) {
        if (new CheckmateDetector(game.position()).isCheckmate()) return new MovePieceResult.GameFinished(game, Ending.CHECKMATE);
        if (new CheckmateDetector(game.position()).isStalemate()) return new MovePieceResult.GameFinished(game, Ending.STALEMATE);
        if (new SpecialEndingDetector(game).isInsufficientMaterial()) return new MovePieceResult.GameFinished(game, Ending.INSUFFICIENT_MATERIAL);
        if (new SpecialEndingDetector(game).isThreefoldRepetition()) return new MovePieceResult.GameFinished(game, Ending.THREEFOLD_REPETITION);
        if (new SpecialEndingDetector(game).isFiftyMoveRule()) return new MovePieceResult.GameFinished(game, Ending.FIFTY_MOVE_RULE);
        return new MovePieceResult.Played(game);
    }
}
