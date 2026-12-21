package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.Move;

public class DifferentSquaresRule implements Rule {
    @Override
    public boolean isValid(Move move) {
        return ! move.from().equals(move.to());
    }
}
