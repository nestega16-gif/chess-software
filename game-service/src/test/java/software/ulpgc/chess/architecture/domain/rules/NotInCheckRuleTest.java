package software.ulpgc.chess.architecture.domain.rules;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Position;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.chess.architecture.fixtures.Moves.move;
import static software.ulpgc.chess.architecture.fixtures.PositionBuilder.position;

@DisplayName("NotInCheckRule")
class NotInCheckRuleTest {

    private static boolean isValid(Position position, String from, String to) {
        return new NotInCheckRule(position).isValid(move(from, to));
    }

    @Nested
    @DisplayName("Piezas clavadas")
    class Pins {

        @Test
        @DisplayName("una pieza clavada no puede salir de la línea del ataque")
        void pinned_piece_cannot_leave_line() {
            assertFalse(isValid(position().with("e1", "K").with("e2", "B").with("e8", "r").with("a8", "k").build(), "e2", "d3"));
        }

        @Test
        @DisplayName("una pieza clavada puede moverse dentro de la línea del ataque")
        void pinned_piece_can_move_along_line() {
            assertTrue(isValid(position().with("e1", "K").with("e2", "R").with("e8", "r").with("a8", "k").build(), "e2", "e5"));
        }

        @Test
        @DisplayName("una pieza que tapa una diagonal no puede apartarse")
        void diagonal_blocker_cannot_move() {
            assertFalse(isValid(position().with("e1", "K").with("f2", "P").with("h4", "q").with("a8", "k").build(), "f2", "f3"));
        }
    }

    @Nested
    @DisplayName("Movimientos del rey")
    class KingMoves {

        @Test
        @DisplayName("el rey no puede ir a una casilla atacada por un alfil")
        void attacked_by_bishop() {
            assertFalse(isValid(position().with("e1", "K").with("a5", "b").with("a8", "k").build(), "e1", "d2"));
        }

        @Test
        @DisplayName("el rey puede ir a una casilla no atacada")
        void safe_square() {
            assertTrue(isValid(position().with("e1", "K").with("a5", "b").with("a8", "k").build(), "e1", "f1"));
        }

        @Test
        @DisplayName("el rey no puede ir a una casilla atacada por un caballo")
        void attacked_by_knight() {
            assertFalse(isValid(position().with("e1", "K").with("g4", "n").with("a8", "k").build(), "e1", "f2"));
        }

        @Test
        @DisplayName("el rey no puede quedar junto al rey rival")
        void next_to_enemy_king() {
            assertFalse(isValid(position().with("e1", "K").with("e3", "k").build(), "e1", "e2"));
        }

        @Test
        @DisplayName("el rey puede capturar una pieza que no está defendida")
        void captures_undefended_piece() {
            assertTrue(isValid(position().with("e1", "K").with("e2", "q").with("a8", "k").build(), "e1", "e2"));
        }

        @Test
        @DisplayName("el rey no puede capturar una pieza defendida")
        void cannot_capture_defended_piece() {
            assertFalse(isValid(position().with("e1", "K").with("e2", "q").with("e8", "r").with("a8", "k").build(), "e1", "e2"));
        }
    }

    @Nested
    @DisplayName("Ataques de peón")
    class PawnAttacks {

        @Test
        @DisplayName("un peón negro ataca en diagonal hacia abajo")
        void black_pawn_attacks_diagonally() {
            assertFalse(isValid(position().with("e1", "K").with("e3", "p").with("a8", "k").build(), "e1", "d2"));
        }

        @Test
        @DisplayName("un peón negro no ataca la casilla de delante")
        void black_pawn_does_not_attack_forward() {
            assertTrue(isValid(position().with("e1", "K").with("e3", "p").with("a8", "k").build(), "e1", "e2"));
        }

        @Test
        @DisplayName("un peón blanco ataca en diagonal hacia arriba")
        void white_pawn_attacks_diagonally() {
            assertFalse(isValid(position().with("e8", "k").with("d6", "P").with("a1", "K").blackToMove().build(), "e8", "e7"));
        }
    }

    @Nested
    @DisplayName("Salir del jaque")
    class EscapingCheck {

        private final Position inCheck = position().with("e1", "K").with("e8", "r").with("d2", "B").with("a2", "P").with("a8", "k").build();

        @Test
        @DisplayName("tapar el jaque es válido")
        void blocking() {
            assertTrue(isValid(inCheck, "d2", "e3"));
        }

        @Test
        @DisplayName("un movimiento que no resuelve el jaque no es válido")
        void ignoring_check() {
            assertFalse(isValid(inCheck, "a2", "a3"));
        }

        @Test
        @DisplayName("capturar la pieza que da jaque es válido")
        void capturing_attacker() {
            assertTrue(isValid(position().with("e1", "K").with("e2", "q").with("d1", "Q").with("a8", "k").build(), "d1", "e2"));
        }
    }

    @Nested
    @DisplayName("Captura al paso")
    class EnPassant {

        @Test
        @DisplayName("no es válida si al retirar el peón capturado el rey queda en jaque")
        void captured_pawn_was_shielding_the_king() {
            assertFalse(isValid(position().with("a5", "K").with("d5", "P").with("e5", "p").with("h5", "r").with("h8", "k").enPassant("e6").build(), "d5", "e6"));
        }

        @Test
        @DisplayName("es válida si captura al peón que da jaque")
        void captured_pawn_was_giving_check() {
            assertTrue(isValid(position().with("d4", "K").with("d5", "P").with("e5", "p").with("h8", "k").enPassant("e6").build(), "d5", "e6"));
        }
    }

    @Test
    @DisplayName("en la posición inicial, e2-e4 no deja al rey en jaque")
    void initial_position() {
        assertTrue(isValid(Game.initialGame().position(), "e2", "e4"));
    }
}
