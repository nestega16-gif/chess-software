package software.ulpgc.chess.architecture.domain.rules.piecemovement;

import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.domain.rules.NotInCheckRule;
import software.ulpgc.chess.architecture.model.Color;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.File;
import software.ulpgc.chess.architecture.model.board.Rank;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.model.state.CastlingRightsType;

import static software.ulpgc.chess.architecture.model.state.CastlingRightsType.*;

public class CastlingMovementRule implements Rule {
    private final Position position;
    private final Rule notInCheck;

    public CastlingMovementRule(Position position) {
        this.position = position;
        this.notInCheck = new NotInCheckRule(position);
    }

    @Override
    public boolean isValid(Move move) {
        return isCastlingShape(move)
                && hasCastlingRight(move)
                && isPathClearToRook(move)
                && isNotInCheck(move)
                && isPassingSquareSafe(move);
    }


    private boolean isCastlingShape(Move move) {
        return move.from().equals(new Square(File.E, backRank())) && move.isHorizontal() && move.fileDistance() == 2;
    }

    private boolean hasCastlingRight(Move move) {
        return position.state().castlingRights()
                .map(rights -> rights.castlingRightsTypes().contains(castlingType(move)))
                .orElse(false);
    }

    private CastlingRightsType castlingType(Move move) {
        if (isWhite()) return isKingSide(move) ? WhiteKingSide : WhiteQueenSide;
        return isKingSide(move) ? BlackKingSide : BlackQueenSide;
    }

    private boolean isPathClearToRook(Move move) {
        return position.board().isPathClear(move.from(), rookSquare(move));
    }

    private boolean isNotInCheck(Move move) {
        return notInCheck.isValid(new Move(move.from(), move.from()));
    }

    private boolean isPassingSquareSafe(Move move) {
        return notInCheck.isValid(new Move(move.from(), passingSquare(move)));
    }

    private Square rookSquare(Move move) {
        return new Square(isKingSide(move) ? File.H : File.A, backRank());
    }

    private Square passingSquare(Move move) {
        return new Square(isKingSide(move) ? File.F : File.D, backRank());
    }

    private boolean isKingSide(Move move) {
        return move.fileDifference() > 0;
    }

    private Rank backRank() {
        return isWhite() ? Rank.R1 : Rank.R8;
    }

    private boolean isWhite() {
        return position.state().activeColor() == Color.White;
    }

}
