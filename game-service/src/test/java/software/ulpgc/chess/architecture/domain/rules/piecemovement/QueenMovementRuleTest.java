package software.ulpgc.chess.architecture.domain.rules.piecemovement;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import software.ulpgc.chess.architecture.model.Position;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.chess.architecture.fixtures.Moves.move;
import static software.ulpgc.chess.architecture.fixtures.PositionBuilder.position;

@DisplayName("QueenMovementRule")
class QueenMovementRuleTest {

    private static boolean isValid(Position position, String from, String to) {
        return new QueenMovementRule(position).isValid(move(from, to));
    }

    @ParameterizedTest(name = "d4 -> {0}")
    @CsvSource({"d8", "a4", "h8", "a1", "g1"})
    @DisplayName("se mueve en línea recta o en diagonal con el camino libre")
    void straight_or_diagonal_clear(String to) {
        assertTrue(isValid(position().with("d4", "Q").build(), "d4", to));
    }

    @ParameterizedTest(name = "d4 -> {0}")
    @CsvSource({"e6", "f5", "b3"})
    @DisplayName("no se mueve en L")
    void not_l_shape(String to) {
        assertFalse(isValid(position().with("d4", "Q").build(), "d4", to));
    }

    @Test
    @DisplayName("no salta piezas en línea recta")
    void blocked_straight() {
        assertFalse(isValid(position().with("d4", "Q").with("d6", "p").build(), "d4", "d8"));
    }

    @Test
    @DisplayName("no salta piezas en diagonal")
    void blocked_diagonal() {
        assertFalse(isValid(position().with("d4", "Q").with("f6", "p").build(), "d4", "h8"));
    }
}
