package software.ulpgc.chess.architecture.model;


public record Position(Board board, State gameStatus) {
    static Position initialPosition() {
        return new Position(Board.initialBoard(), State.initialState());
    }
}
