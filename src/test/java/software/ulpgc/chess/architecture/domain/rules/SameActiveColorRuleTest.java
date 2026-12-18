package software.ulpgc.chess.architecture.domain.rules;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Position;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.chess.architecture.fixtures.Moves.move;
import static software.ulpgc.chess.architecture.fixtures.PositionBuilder.position;

@DisplayName("SameActiveColorRule")
class SameActiveColorRuleTest {

    @Test
    @DisplayName("con turno de blancas, acepta mover una pieza blanca y rechaza una negra")
    void white_to_move() {
        SameActiveColorRule rule = new SameActiveColorRule(position().with("e1", "K").with("e8", "k").build());

        assertTrue(rule.isValid(move("e1", "e2")));
        assertFalse(rule.isValid(move("e8", "e7")));
    }

    @Test
    @DisplayName("con turno de negras, acepta mover una pieza negra y rechaza una blanca")
    void black_to_move() {
        SameActiveColorRule rule = new SameActiveColorRule(position().with("e1", "K").with("e8", "k").blackToMove().build());

        assertTrue(rule.isValid(move("e8", "e7")));
        assertFalse(rule.isValid(move("e1", "e2")));
    }
}
