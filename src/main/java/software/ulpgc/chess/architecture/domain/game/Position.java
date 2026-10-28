package software.ulpgc.chess.architecture.domain.game;


import software.ulpgc.chess.architecture.domain.model.Board;
import software.ulpgc.chess.architecture.domain.model.Color;

public record Position(Board board, GameStatus gameStatus) {

    public static Position of(Board board, GameStatus gameStatus) {
        return new Position(board, gameStatus);
    }

    // todo --> reevaluate the GameStatus --> cambia la firma
    public Position move(Board newBoard) {
        Color updatedActiveColor = updateColor(gameStatus.activeColor());
        CastlingRights updatedCastlingRights = updateCastlingRights();
        EnPassantRights updatedEnPassantRights = updateEnPassantRights();
        int updatedHalfmoveClock = updateHalfmoveClock();
        int updatedTurn = updateTurn();

        return new Position(newBoard, new GameStatus(updatedActiveColor, updatedCastlingRights, updatedEnPassantRights, updatedHalfmoveClock, updatedTurn));
    }

    private int updateHalfmoveClock() {
        return 0;
    }

    private EnPassantRights updateEnPassantRights() {
        return null;
    }

    private CastlingRights updateCastlingRights() {
        return null;
    }


    private Color updateColor(Color color) {
        return color == Color.White ? Color.Black : Color.White;
    }



    private int updateTurn() {
        return gameStatus.turn() + 1;
    }
}
