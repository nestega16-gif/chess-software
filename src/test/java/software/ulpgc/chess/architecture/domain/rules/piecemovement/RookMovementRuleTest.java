package software.ulpgc.chess.architecture.domain.rules.piecemovement;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import software.ulpgc.chess.architecture.model.Position;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.chess.architecture.fixtures.Moves.move;
import static software.ulpgc.chess.architecture.fixtures.PositionBuilder.position;

@DisplayName("RookMovementRule")
class RookMovementRuleTest {

    private static boolean isValid(Position position, String from, String to) {
        return new RookMovementRule(position).isValid(move(from, to));
    }

    @ParameterizedTest(name = "d4 -> {0}")
    @CsvSource({"d8", "d1", "a4", "h4"})
    @DisplayName("se mueve en línea recta con el camino libre")
    void straight_clear(String to) {
        assertTrue(isValid(position().with("d4", "R").build(), "d4", to));
    }

    @ParameterizedTest(name = "d4 -> {0}")
    @CsvSource({"g7", "e6", "a1"})
    @DisplayName("no se mueve en diagonal ni en L")
    void not_straight(String to) {
        assertFalse(isValid(position().with("d4", "R").build(), "d4", to));
    }

    @Test
    @DisplayName("no salta piezas")
    void blocked() {
        assertFalse(isValid(position().with("d4", "R").with("d6", "p").build(), "d4", "d8"));
    }
}
