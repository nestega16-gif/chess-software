package software.ulpgc.chess.architecture.domain.rules.piecemovement;

import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;

public class KingMovementRule implements Rule {
    private final Position position;

    public KingMovementRule(Position position) {
        this.position = position;
    }

    @Override
    public boolean isValid(Move move) {
        return position.isPathClear(move) && move.isSingleStep();
    }
}
