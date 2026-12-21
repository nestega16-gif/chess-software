package software.ulpgc.chess.architecture.domain.rules.piecemovement;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import software.ulpgc.chess.architecture.fixtures.PositionBuilder;
import software.ulpgc.chess.architecture.model.Position;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.chess.architecture.fixtures.Moves.move;
import static software.ulpgc.chess.architecture.fixtures.PositionBuilder.position;

@DisplayName("CastlingMovementRule")
class CastlingMovementRuleTest {

    private static boolean isValid(Position position, String from, String to) {
        return new CastlingMovementRule(position).isValid(move(from, to));
    }

    /** Reyes y torres en sus casillas iniciales, con todos los derechos. */
    private static PositionBuilder readyToCastle() {
        return position()
                .with("e1", "K").with("a1", "R").with("h1", "R")
                .with("e8", "k").with("a8", "r").with("h8", "r")
                .castling("KQkq");
    }

    @Nested
    @DisplayName("Enroques válidos")
    class Valid {

        @ParameterizedTest(name = "blancas {0} -> {1}")
        @CsvSource({"e1, g1", "e1, c1"})
        @DisplayName("las blancas enrocan corto y largo")
        void white(String from, String to) {
            assertTrue(isValid(readyToCastle().build(), from, to));
        }

        @ParameterizedTest(name = "negras {0} -> {1}")
        @CsvSource({"e8, g8", "e8, c8"})
        @DisplayName("las negras enrocan corto y largo")
        void black(String from, String to) {
            assertTrue(isValid(readyToCastle().blackToMove().build(), from, to));
        }

        @Test
        @DisplayName("que b1 esté atacada no impide el enroque largo")
        void b1_attacked_does_not_matter() {
            assertTrue(isValid(readyToCastle().with("b5", "r").build(), "e1", "c1"));
        }
    }

    @Nested
    @DisplayName("Derechos de enroque")
    class Rights {

        @Test
        @DisplayName("sin derechos no se puede enrocar")
        void no_rights() {
            Position position = position().with("e1", "K").with("h1", "R").with("e8", "k").build();

            assertFalse(isValid(position, "e1", "g1"));
        }

        @Test
        @DisplayName("sin el derecho de ese lado no se puede enrocar por él")
        void missing_side() {
            assertFalse(isValid(readyToCastle().castling("Qkq").build(), "e1", "g1"));
        }

        @Test
        @DisplayName("los derechos del rival no sirven")
        void opponent_rights() {
            assertFalse(isValid(readyToCastle().castling("kq").build(), "e1", "g1"));
        }
    }

    @Nested
    @DisplayName("Camino entre rey y torre")
    class Path {

        @Test
        @DisplayName("una pieza en f1 o g1 impide el enroque corto")
        void blocked_king_side() {
            assertFalse(isValid(readyToCastle().with("g1", "N").build(), "e1", "g1"));
            assertFalse(isValid(readyToCastle().with("f1", "B").build(), "e1", "g1"));
        }

        @Test
        @DisplayName("una pieza en b1 impide el enroque largo")
        void blocked_b1() {
            assertFalse(isValid(readyToCastle().with("b1", "N").build(), "e1", "c1"));
        }
    }

    @Nested
    @DisplayName("Jaques")
    class Checks {

        @Test
        @DisplayName("no se puede enrocar estando en jaque")
        void in_check() {
            assertFalse(isValid(readyToCastle().with("e5", "r").build(), "e1", "g1"));
        }

        @Test
        @DisplayName("el rey no puede pasar por una casilla atacada")
        void passing_square_attacked() {
            assertFalse(isValid(readyToCastle().with("f5", "r").build(), "e1", "g1"));
            assertFalse(isValid(readyToCastle().with("d5", "r").build(), "e1", "c1"));
        }
    }

    @Nested
    @DisplayName("Movimientos que no son enroque")
    class NotCastling {

        @ParameterizedTest(name = "e1 -> {0}")
        @CsvSource({"f1", "d1", "b1", "e2"})
        @DisplayName("el rey no se desplaza dos columnas por su fila")
        void wrong_shape(String to) {
            assertFalse(isValid(readyToCastle().build(), "e1", to));
        }
    }
}
