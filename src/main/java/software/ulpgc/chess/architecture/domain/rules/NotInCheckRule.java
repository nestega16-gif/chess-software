package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.Color;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Map;

public class NotInCheckRule implements Rule {
    private final Position position;

    public NotInCheckRule(Position position) {
        this.position = position;
    }

    @Override
    public boolean isValid(Move move) {
        Board board = position.after(move).board();
        return !isAttacked(board, board.kingSquare(position.state().activeColor()));
    }

    private boolean isAttacked(Board board, Square target) {
        return board.pieces().entrySet().stream()
                .filter(entry -> entry.getValue().color() != activeColor())
                .anyMatch(entry -> attacks(board, entry.getValue(), new Move(entry.getKey(), target)));
    }

    private boolean attacks(Board board, Piece attacker, Move attack) {
        return switch (attacker.type()) {
            case Pawn -> pawnAttacks(attacker, attack);
            case Knight -> attack.isLShape();
            case Bishop -> attack.isDiagonal() && board.isPathClear(attack);
            case Rook -> attack.isStraight() && board.isPathClear(attack);
            case Queen -> (attack.isStraight() || attack.isDiagonal()) && board.isPathClear(attack);
            case King -> attack.isSingleStep();
        };
    }

    private boolean pawnAttacks(Piece pawn, Move attack) {
        return pawn.isWhite() ? attack.isDiagonalSingleStepUpwards() : attack.isDiagonalSingleStepDownwards();
    }

    private Color activeColor() {
        return position.state().activeColor();
    }
}
