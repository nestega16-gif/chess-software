package software.ulpgc.chess.Infraestructure.adapters;

import software.ulpgc.chess.architecture.domain.model.Board;
import software.ulpgc.chess.architecture.domain.model.Piece;
import software.ulpgc.chess.architecture.domain.model.Square;
import software.ulpgc.chess.architecture.ports.BoardDeserializer;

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
        Map<Square, Piece> piecesAtBoard = new HashMap<>();
        IntStream.range(0, BOARD_SIZE_ZERO_BASED)
                .forEach(i -> placeRank(piecesAtBoard, boardPieces[i], BOARD_SIZE_ZERO_BASED - i -1));
        return new Board(piecesAtBoard);
    }

    private void placeRank(Map<Square, Piece> piecesAtBoard, String rowPieces, int rankValue) {
        int fileValue = 0;
        for(char character: rowPieces.toCharArray()) {
            if(Character.isDigit(character)) fileValue += Character.getNumericValue(character);
            else placePiece(piecesAtBoard, character, rankValue, fileValue++);
        }
    }

    private void placePiece(Map<Square, Piece> piecesAtBoard, char piece, int rankValue, int fileValue) {
        piecesAtBoard.put(Square.of(rankValue,fileValue), Piece.fromSymbol(piece));
    }


}
