package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.Color;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

public class CheckDetector {
    private final Position position;

    public CheckDetector(Position position) {
        this.position = position;
    }

    public boolean isInCheck(Color color) {
        return isAttacked(position.board().kingSquare(color), color);
    }

    private boolean isAttacked(Square target, Color defender) {
        return position.board().pieces().entrySet().stream()
                .filter(entry -> entry.getValue().color() != defender)
                .anyMatch(entry -> attacks(entry.getValue(), new Move(entry.getKey(), target)));
    }

    private boolean attacks(Piece attacker, Move attack) {
        return switch (attacker.type()) {
            case Pawn -> pawnAttacks(attacker, attack);
            case Knight -> attack.isLShape();
            case Bishop -> attack.isDiagonal() && position.isPathClear(attack);
            case Rook -> attack.isStraight() && position.isPathClear(attack);
            case Queen -> (attack.isStraight() || attack.isDiagonal()) && position.isPathClear(attack);
            case King -> attack.isSingleStep();
        };
    }

    private boolean pawnAttacks(Piece pawn, Move attack) {
        return pawn.isWhite() ? attack.isDiagonalSingleStepUpwards() : attack.isDiagonalSingleStepDownwards();
    }
}
