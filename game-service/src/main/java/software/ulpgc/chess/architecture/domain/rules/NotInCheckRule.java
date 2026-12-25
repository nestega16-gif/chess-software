package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.domain.CheckDetector;
import software.ulpgc.chess.architecture.domain.MoveExecutor;
import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.PlayedMove;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.PromotionPiece;

import java.util.List;
import java.util.Optional;

public class NotInCheckRule implements Rule {
    private final Position position;

    public NotInCheckRule(Position position) {
        this.position = position;
    }

    @Override
    public boolean isValid(Move move) {
        return !new CheckDetector(positionAfter(move)).isInCheck(position.state().activeColor());
    }

    private Position positionAfter(Move move) {
        return new MoveExecutor(new Game(List.of(), position)).execute(asPlayedMove(move)).position();
    }

    private PlayedMove asPlayedMove(Move move) {
        return new PlayedMove(move, Optional.of(PromotionPiece.Queen));
    }
}
