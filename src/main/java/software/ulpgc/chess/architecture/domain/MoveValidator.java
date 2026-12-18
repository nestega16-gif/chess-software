package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.domain.rules.*;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;

import java.util.List;

public class MoveValidator {
    private final Position position;
    private final List<Rule> rules;


    public MoveValidator(Position position) {
        this.position = position;
        this.rules = moveRules();
    }

    private List<Rule> moveRules() {
        return List.of(
                new DifferentSquaresRule(),
                new ExistsPieceAtOriginRule(position),
                new SameActiveColorRule(position),
                new CapturingAnEnemyRule(position),
                new NotInCheckRule(position),
                new PieceMovementRule(position)
                );
    }


    public boolean isValid(Move move) {
        return rules.stream().allMatch(r->r.isValid(move));
    }
}
