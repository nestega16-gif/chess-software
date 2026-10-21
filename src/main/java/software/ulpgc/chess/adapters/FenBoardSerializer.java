package software.ulpgc.chess.adapters;

import software.ulpgc.chess.domain.model.Board;
import software.ulpgc.chess.domain.model.File;
import software.ulpgc.chess.domain.model.Piece;
import software.ulpgc.chess.domain.model.Rank;
import software.ulpgc.chess.domain.model.Square;
import software.ulpgc.chess.ports.BoardSerializer;

import java.util.Arrays;
import java.util.StringJoiner;

public class FenBoardSerializer implements BoardSerializer {

    private static final Rank[] RANKS_TOP_TO_BOTTOM = {
        Rank.R8, Rank.R7, Rank.R6, Rank.R5, Rank.R4, Rank.R3, Rank.R2, Rank.R1
    };

    private static final File[] FILES_LEFT_TO_RIGHT = {
        File.A, File.B, File.C, File.D, File.E, File.F, File.G, File.H
    };

    @Override
    public String serialize(Board board) {
        return serializeRanks(board);
    }

    private String serializeRanks(Board board) {
        StringJoiner joiner = new StringJoiner("/");
        Arrays.stream(RANKS_TOP_TO_BOTTOM).map(rank -> serializeRank(board, rank)).forEach(joiner::add);
        return joiner.toString();
    }

    private String serializeRank(Board board, Rank rank) {
        StringBuilder row = new StringBuilder();
        int emptyCount = 0;
        for (File file : FILES_LEFT_TO_RIGHT)
            emptyCount = appendSquare(board, rank, file, row, emptyCount);
        appendPendingEmpties(row, emptyCount);
        return row.toString();
    }

    private int appendSquare(Board board, Rank rank, File file, StringBuilder row, int emptyCount) {
        Piece piece = board.pieceAt(file, rank);
        if (isEmpty(piece)) return emptyCount + 1;
        appendPendingEmpties(row, emptyCount);
        appendPiece(row, piece);
        return 0;
    }

    private boolean isEmpty(Piece piece) {
        return piece == null;
    }

    private void appendPendingEmpties(StringBuilder row, int emptyCount) {
        if (emptyCount > 0) row.append(emptyCount);
    }

    private void appendPiece(StringBuilder row, Piece piece) {
        row.append(piece.getSymbol());
    }
}
