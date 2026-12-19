package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.Color;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.PromotionPiece;
import software.ulpgc.chess.architecture.model.board.File;
import software.ulpgc.chess.architecture.model.board.Rank;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

public class CheckmateDetector {
    private final Position position;
    private final MoveValidator validator;

    public CheckmateDetector(Position position) {
        this.position = position;
        this.validator = new MoveValidator(position, Optional.of(PromotionPiece.Queen));
    }

    public boolean isCheckmate() {
        return isInCheck() && hasNoLegalMoves();
    }

    public boolean isStalemate() {
        return !isInCheck() && hasNoLegalMoves();
    }

    private boolean isInCheck() {
        return new CheckDetector(position).isInCheck(activeColor());
    }

    private boolean hasNoLegalMoves() {
        return candidateMoves().noneMatch(validator::isValid);
    }

    private Stream<Move> candidateMoves() {
        return ownSquares().flatMap(this::movesFrom);
    }

    private Stream<Square> ownSquares() {
        return activeColor() == Color.White ? position.whitePieceSquares() : position.blackPieceSquares();
    }

    private Stream<Move> movesFrom(Square from) {
        return allSquares().map(to -> new Move(from, to));
    }

    private Stream<Square> allSquares() {
        return Arrays.stream(File.values()).flatMap(file -> Arrays.stream(Rank.values()).map(rank -> new Square(file, rank)));
    }

    private Color activeColor() {
        return position.state().activeColor();
    }
}
