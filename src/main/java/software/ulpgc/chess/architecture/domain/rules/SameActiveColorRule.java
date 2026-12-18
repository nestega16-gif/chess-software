package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;

public class SameActiveColorRule implements Rule {
    private final Position position;

    public SameActiveColorRule(Position position) {
        this.position = position;
    }

    @Override
    public boolean isValid(Move move) {
        return position.pieceAt(move.from()).color() == position.state().activeColor();
    }
}
