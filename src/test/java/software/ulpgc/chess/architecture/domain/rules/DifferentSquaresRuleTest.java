package software.ulpgc.chess.architecture.domain.rules;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.chess.architecture.fixtures.Moves.move;

@DisplayName("DifferentSquaresRule")
class DifferentSquaresRuleTest {

    private final DifferentSquaresRule rule = new DifferentSquaresRule();

    @Test
    @DisplayName("acepta un movimiento entre casillas distintas")
    void different_squares() {
        assertTrue(rule.isValid(move("e2", "e4")));
    }

    @Test
    @DisplayName("rechaza un movimiento a la misma casilla")
    void same_square() {
        assertFalse(rule.isValid(move("e2", "e2")));
    }
}
