package software.ulpgc.chess.architecture.domain.rules;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Position;

import static software.ulpgc.chess.architecture.fixtures.Moves.move;
import static software.ulpgc.chess.architecture.fixtures.PositionBuilder.position;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CapturingAnEnemyRule")
class CapturingAnEnemyRuleTest {

    private final Position position = position()
            .with("e1", "K").with("e8", "k").with("d1", "Q").with("d2", "P").with("d7", "p").build();
    private final CapturingAnEnemyRule rule = new CapturingAnEnemyRule(position);

    @Test
    @DisplayName("acepta mover a una casilla vacía")
    void empty_destination() {
        assertTrue(rule.isValid(move("d1", "c2")));
    }

    @Test
    @DisplayName("acepta capturar una pieza rival")
    void enemy_at_destination() {
        assertTrue(rule.isValid(move("d1", "d7")));
    }

    @Test
    @DisplayName("rechaza capturar una pieza propia")
    void own_piece_at_destination() {
        assertFalse(rule.isValid(move("d1", "d2")));
    }

    @Test
    @DisplayName("con turno de negras, rechaza capturar una pieza negra")
    void black_cannot_capture_black() {
        Position blackToMove = position().with("e1", "K").with("e8", "k").with("d8", "q").with("d7", "p").blackToMove().build();

        assertFalse(new CapturingAnEnemyRule(blackToMove).isValid(move("d8", "d7")));
    }
}
