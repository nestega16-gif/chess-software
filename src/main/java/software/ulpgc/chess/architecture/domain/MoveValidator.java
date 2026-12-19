package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.domain.rules.*;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.PlayedMove;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.PromotionPiece;

import java.util.List;
import java.util.Optional;

public class MoveValidator {
    private final Position position;
    private final Optional<PromotionPiece> promotionPiece;
    private final List<Rule> rules;


    public MoveValidator(Position position, Optional<PromotionPiece> promotionPiece) {
        this.position = position;
        this.promotionPiece = promotionPiece;
        this.rules = moveRules();
    }

    private List<Rule> moveRules() {
        return List.of(
                new DifferentSquaresRule(),
                new ExistsPieceAtOriginRule(position),
                new SameActiveColorRule(position),
                new CapturingAnEnemyRule(position),
                new NotInCheckRule(position),
                new PieceMovementRule(position),
                new ExistsPromotionPieceWhilePromotingRule(position, promotionPiece)
                );
    }


    public boolean isValid(Move move) {
        return rules.stream().allMatch(r->r.isValid(move));
    }
}
