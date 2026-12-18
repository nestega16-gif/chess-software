package software.ulpgc.chess.architecture.domain.rules.piecemovement;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Position;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.chess.architecture.fixtures.Moves.move;
import static software.ulpgc.chess.architecture.fixtures.PositionBuilder.position;

@DisplayName("PawnMovementRule")
class PawnMovementRuleTest {

    private static boolean isValid(Position position, String from, String to) {
        return new PawnMovementRule(position).isValid(move(from, to));
    }

    @Nested
    @DisplayName("Peón blanco")
    class White {

        @Test
        @DisplayName("avanza una casilla")
        void single_step() {
            assertTrue(isValid(position().with("e3", "P").build(), "e3", "e4"));
        }

        @Test
        @DisplayName("avanza dos casillas desde la fila 2")
        void double_step_from_start() {
            assertTrue(isValid(position().with("e2", "P").build(), "e2", "e4"));
        }

        @Test
        @DisplayName("no avanza dos casillas fuera de la fila 2")
        void double_step_outside_start() {
            assertFalse(isValid(position().with("e3", "P").build(), "e3", "e5"));
        }

        @Test
        @DisplayName("no avanza a una casilla ocupada")
        void blocked_single_step() {
            assertFalse(isValid(position().with("e2", "P").with("e3", "n").build(), "e2", "e3"));
        }

        @Test
        @DisplayName("no avanza dos casillas si la intermedia está ocupada")
        void blocked_double_step() {
            assertFalse(isValid(position().with("e2", "P").with("e3", "n").build(), "e2", "e4"));
        }

        @Test
        @DisplayName("no avanza dos casillas si la de destino está ocupada")
        void occupied_double_step_destination() {
            assertFalse(isValid(position().with("e2", "P").with("e4", "n").build(), "e2", "e4"));
        }

        @Test
        @DisplayName("captura en diagonal hacia delante")
        void diagonal_capture() {
            assertTrue(isValid(position().with("e4", "P").with("d5", "p").build(), "e4", "d5"));
        }

        @Test
        @DisplayName("no se mueve en diagonal a una casilla vacía")
        void diagonal_to_empty() {
            assertFalse(isValid(position().with("e4", "P").build(), "e4", "d5"));
        }

        @Test
        @DisplayName("no retrocede ni captura hacia atrás")
        void backwards() {
            assertFalse(isValid(position().with("e4", "P").build(), "e4", "e3"));
            assertFalse(isValid(position().with("e4", "P").with("d3", "p").build(), "e4", "d3"));
        }
    }

    @Nested
    @DisplayName("Peón negro")
    class Black {

        @Test
        @DisplayName("avanza una casilla hacia abajo")
        void single_step() {
            assertTrue(isValid(position().with("e6", "p").blackToMove().build(), "e6", "e5"));
        }

        @Test
        @DisplayName("avanza dos casillas desde la fila 7")
        void double_step_from_start() {
            assertTrue(isValid(position().with("e7", "p").blackToMove().build(), "e7", "e5"));
        }

        @Test
        @DisplayName("captura en diagonal hacia abajo")
        void diagonal_capture() {
            assertTrue(isValid(position().with("e5", "p").with("f4", "P").blackToMove().build(), "e5", "f4"));
        }

        @Test
        @DisplayName("no sube")
        void upwards() {
            assertFalse(isValid(position().with("e5", "p").blackToMove().build(), "e5", "e6"));
        }
    }
}
