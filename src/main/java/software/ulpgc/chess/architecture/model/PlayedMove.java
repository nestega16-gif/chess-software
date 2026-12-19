package software.ulpgc.chess.architecture.model;

import java.util.Optional;

public record PlayedMove(Move move, Optional<PromotionPiece> promotionPiece) {
    public boolean hasPromotionPiece(){ return promotionPiece.isPresent(); }
}
