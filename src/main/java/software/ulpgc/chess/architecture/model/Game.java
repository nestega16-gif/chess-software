package software.ulpgc.chess.architecture.model;

import java.util.List;

public record Game(List<Move> moves, Position position) {
    public static Game initialGame(){
        return new Game(List.of(), Position.initialPosition());
    }
}
