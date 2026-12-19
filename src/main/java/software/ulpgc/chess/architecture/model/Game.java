package software.ulpgc.chess.architecture.model;

import java.util.ArrayList;
import java.util.List;

public record Game(List<PlayedMove> moves, Position position) {
    public static Game initialGame(){
        return new Game(new ArrayList<>(List.of()), Position.initialPosition());
    }

    public Game with(PlayedMove move, Position position) {
        List<PlayedMove> updatedMoves = new ArrayList<>(this.moves);
        updatedMoves.add(move);
        return new Game(updatedMoves, position);
    }
}
