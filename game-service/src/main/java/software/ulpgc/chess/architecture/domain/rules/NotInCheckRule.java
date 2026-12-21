package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.domain.CheckDetector;
import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;

public class NotInCheckRule implements Rule {
    private final Position position;

    public NotInCheckRule(Position position) {
        this.position = position;
    }

    @Override
    public boolean isValid(Move move) {
        return !new CheckDetector(position.after(move)).isInCheck(position.state().activeColor());
    }
}
