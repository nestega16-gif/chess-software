package software.ulpgc.chess.architecture.fixtures;

import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.board.Square;

public final class Moves {
    private Moves() {
    }

    public static Move move(String from, String to) {
        return new Move(Square.from(from), Square.from(to));
    }
}
