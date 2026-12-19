package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.PlayedMove;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.PromotionPiece;
import software.ulpgc.chess.architecture.model.board.Rank;

import java.util.Optional;

public class ExistsPromotionPieceWhilePromotingRule implements Rule {
    private final Position position;
    private final Optional<PromotionPiece> promotionPiece;

    public ExistsPromotionPieceWhilePromotingRule(Position position, Optional<PromotionPiece> promotionPiece) {
        this.position = position;
        this.promotionPiece = promotionPiece;
    }

    @Override
    public boolean isValid(Move move) {
        return isNotPromotion(move) || promotionPiece.isPresent();
    }

    private boolean isNotPromotion(Move move) {
        return isNotPawn(move) || isNotAtTheEnd(move);
    }

    private boolean isNotPawn(Move move) {
        return !(position.pieceAt(move.from()).isPawn());
    }

    private boolean isNotAtTheEnd(Move move) {
        return move.to().rank() != Rank.R8 && move.to().rank() != Rank.R1;
    }
}
