package software.ulpgc.chess.architecture.domain.rules.piecemovement;

import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.Color;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;

public class EnPassantMovementRule implements Rule {
    private final Position position;

    public EnPassantMovementRule(Position position) {
        this.position = position;
    }

    @Override
    public boolean isValid(Move move) {
        return position.hasEnPassantRights() && isEnPassantTarget(move) && (whiteMove(move) || blackMove(move));
    }

    private boolean isEnPassantTarget(Move move) {
        return position.state().enPassantRights().orElseThrow().square().equals(move.to());
    }

    private boolean whiteMove(Move move) {
        return position.state().activeColor() == Color.White && move.isDiagonalSingleStepUpwards();
    }

    private boolean blackMove(Move move) {
        return position.state().activeColor() == Color.Black && move.isDiagonalSingleStepDownwards();
    }

}
