package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;

public class ExistsPieceAtOriginRule implements Rule {
    private final Position position;

    public ExistsPieceAtOriginRule(Position position) {
        this.position = position;
    }

    @Override
    public boolean isValid(Move move) {
        return position.pieceAt(move.from()) != null;
    }
}
