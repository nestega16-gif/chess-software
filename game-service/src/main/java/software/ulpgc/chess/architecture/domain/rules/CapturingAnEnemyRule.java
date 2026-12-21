package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;

public class CapturingAnEnemyRule implements Rule {
    private final Position position;

    public CapturingAnEnemyRule(Position position) {
        this.position = position;
    }

    @Override
    public boolean isValid(Move move) {
        return noPieceToCapture(move) || differentColor(move);
    }

    private boolean noPieceToCapture(Move move) {
        return position.pieceAt(move.to()) == null;
    }

    private boolean differentColor(Move move) {
        return position.pieceAt(move.to()).color() != position.state().activeColor();
    }
}
