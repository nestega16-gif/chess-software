package software.ulpgc.chess.Infraestructure.adapters;

import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.board.PieceType;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.IntStream;

public class FenBoardDeserializer implements BoardDeserializer {
    @Override
    public Board deserialize(String value) {
        return deserialize(value.split("/"));
    }

    private static final int BOARD_SIZE_ZERO_BASED = 8;

    private Board deserialize(String[] boardPieces) {
        Map<Square, PieceType> piecesAtBoard = new HashMap<>();
        IntStream.range(0, BOARD_SIZE_ZERO_BASED)
                .forEach(i -> placeRank(piecesAtBoard, boardPieces[i], BOARD_SIZE_ZERO_BASED - i -1));
        return Board.from(piecesAtBoard);
    }

    private void placeRank(Map<Square, PieceType> piecesAtBoard, String rowPieces, int rankValue) {
        int fileValue = 0;
        for(char character: rowPieces.toCharArray()) {
            if(Character.isDigit(character)) fileValue += Character.getNumericValue(character);
            else placePiece(piecesAtBoard, character, rankValue, fileValue++);
        }
    }

    private void placePiece(Map<Square, PieceType> piecesAtBoard, char piece, int rankValue, int fileValue) {
        piecesAtBoard.put(Square.of(rankValue,fileValue), PieceType.from(piece));
    }


}
