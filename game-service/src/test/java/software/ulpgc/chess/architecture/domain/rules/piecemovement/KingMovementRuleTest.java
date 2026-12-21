package software.ulpgc.chess.architecture.domain.rules.piecemovement;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import software.ulpgc.chess.architecture.model.Position;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.chess.architecture.fixtures.Moves.move;
import static software.ulpgc.chess.architecture.fixtures.PositionBuilder.position;

@DisplayName("KingMovementRule")
class KingMovementRuleTest {

    private static boolean isValid(Position position, String from, String to) {
        return new KingMovementRule(position).isValid(move(from, to));
    }

    @ParameterizedTest(name = "e4 -> {0}")
    @CsvSource({"e5", "f5", "f4", "f3", "e3", "d3", "d4", "d5"})
    @DisplayName("se mueve una casilla en cualquier dirección")
    void single_step(String to) {
        assertTrue(isValid(position().with("e4", "K").build(), "e4", to));
    }

    @ParameterizedTest(name = "e4 -> {0}")
    @CsvSource({"e6", "g4", "g6", "f6"})
    @DisplayName("no se mueve más de una casilla")
    void more_than_one_square(String to) {
        assertFalse(isValid(position().with("e4", "K").build(), "e4", to));
    }
}
