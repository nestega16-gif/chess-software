package software.ulpgc.chess.architecture.domain.rules.piecemovement;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import software.ulpgc.chess.architecture.model.Position;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.chess.architecture.fixtures.Moves.move;
import static software.ulpgc.chess.architecture.fixtures.PositionBuilder.position;

@DisplayName("BishopMovementRule")
class BishopMovementRuleTest {

    private static boolean isValid(Position position, String from, String to) {
        return new BishopMovementRule(position).isValid(move(from, to));
    }

    @ParameterizedTest(name = "d4 -> {0}")
    @CsvSource({"h8", "a1", "a7", "g1"})
    @DisplayName("se mueve en diagonal con el camino libre")
    void diagonal_clear(String to) {
        assertTrue(isValid(position().with("d4", "B").build(), "d4", to));
    }

    @ParameterizedTest(name = "d4 -> {0}")
    @CsvSource({"d8", "h4", "e6"})
    @DisplayName("no se mueve en línea recta ni en L")
    void not_diagonal(String to) {
        assertFalse(isValid(position().with("d4", "B").build(), "d4", to));
    }

    @Test
    @DisplayName("no salta piezas")
    void blocked() {
        assertFalse(isValid(position().with("d4", "B").with("f6", "p").build(), "d4", "h8"));
    }
}
