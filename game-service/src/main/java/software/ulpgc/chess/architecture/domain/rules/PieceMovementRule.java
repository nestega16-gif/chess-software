package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.domain.rules.piecemovement.*;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.PieceType;

import java.util.HashMap;
import java.util.Map;

public class PieceMovementRule implements Rule {
    private final Position position;
    private final Map<PieceType,Rule> regularRules;
    private final Map<PieceType,Rule> specialRules;

    public PieceMovementRule(Position position) {
        this.position = position;
        this.regularRules = regularRules();
        this.specialRules = specialRules();
    }

    private Map<PieceType, Rule> regularRules() {
        return new HashMap<>(Map.ofEntries(
                Map.entry(PieceType.Rook, new RookMovementRule(position)),
                Map.entry(PieceType.Bishop, new BishopMovementRule(position)),
                Map.entry(PieceType.Queen, new QueenMovementRule(position)),
                Map.entry(PieceType.Knight, new KnightMovementRule(position)),
                Map.entry(PieceType.King, new KingMovementRule(position)),
                Map.entry(PieceType.Pawn, new PawnMovementRule(position))
        ));
    }

    private Map<PieceType, Rule> specialRules() {
        return  new HashMap<>(Map.ofEntries(
                Map.entry(PieceType.King, new CastlingMovementRule(position)),
                Map.entry(PieceType.Pawn, new EnPassantMovementRule(position))
        ));
    }

    @Override
    public boolean isValid(Move move) {
        return isRegularMove(move) || isSpecialMove(move);
    }

    private boolean isRegularMove(Move move) {
        return regularRules.get(position.pieceAt(move.from()).type()).isValid(move);
    }

    private boolean isSpecialMove(Move move) {
        if (!specialRules.containsKey(position.pieceAt(move.from()).type())) return false;
        return specialRules.get(position.pieceAt(move.from()).type()).isValid(move);
    }
}
