package software.ulpgc.chess.architecture.domain.rules.piecemovement;

import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.Color;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Rank;
import software.ulpgc.chess.architecture.model.board.Square;

public class PawnMovementRule implements Rule {
    private final Position position;

    public PawnMovementRule(Position position) {
        this.position = position;
    }

    @Override
    public boolean isValid(Move move) {
        return isAdvance(move) || isCapture(move);
    }

    private boolean isAdvance(Move move) {
        return isEmpty(move.to()) && (isSingleStepForward(move) || isDoubleStepFromStart(move));
    }

    private boolean isSingleStepForward(Move move) {
        return isWhite() ? move.isSingleStepUpwards() : move.isSingleStepDownwards();
    }

    private boolean isDoubleStepFromStart(Move move) {
        return move.from().rank() == startingRank() && isDoubleStepForward(move) && position.isPathClear(move);
    }

    private boolean isDoubleStepForward(Move move) {
        return isWhite() ? move.isDoubleStepUpwards() : move.isDoubleStepDownwards();
    }

    private boolean isCapture(Move move) {
        return !isEmpty(move.to()) && isDiagonalStepForward(move);
    }

    private boolean isDiagonalStepForward(Move move) {
        return isWhite() ? move.isDiagonalSingleStepUpwards() : move.isDiagonalSingleStepDownwards();
    }

    private Rank startingRank() {
        return isWhite() ? Rank.R2 : Rank.R7;
    }

    private boolean isEmpty(Square square) {
        return position.pieceAt(square) == null;
    }

    private boolean isWhite() {
        return position.state().activeColor() == Color.White;
    }
}
