package software.ulpgc.chess.architecture.domain.rules.piecemovement;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Position;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.chess.architecture.fixtures.Moves.move;
import static software.ulpgc.chess.architecture.fixtures.PositionBuilder.position;

@DisplayName("KnightMovementRule")
class KnightMovementRuleTest {

    private static boolean isValid(Position position, String from, String to) {
        return new KnightMovementRule(position).isValid(move(from, to));
    }

    @ParameterizedTest(name = "d4 -> {0}")
    @CsvSource({"b5", "c6", "e6", "f5", "f3", "e2", "c2", "b3"})
    @DisplayName("se mueve en L")
    void l_shape(String to) {
        assertTrue(isValid(position().with("d4", "N").build(), "d4", to));
    }

    @ParameterizedTest(name = "d4 -> {0}")
    @CsvSource({"d6", "f6", "d5"})
    @DisplayName("no se mueve en línea recta ni en diagonal")
    void not_l_shape(String to) {
        assertFalse(isValid(position().with("d4", "N").build(), "d4", to));
    }

    @Test
    @DisplayName("salta por encima de las piezas")
    void jumps_over_pieces() {
        assertTrue(isValid(Game.initialGame().position(), "g1", "f3"));
    }

}
