package software.ulpgc.chess.architecture.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static software.ulpgc.chess.architecture.fixtures.Moves.move;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Move")
class MoveTest {

    @Nested
    @DisplayName("Diferencias y distancias")
    class Differences {

        @ParameterizedTest(name = "{0} -> {1}: columnas {2}, filas {3}")
        @CsvSource({"a1, h8, 7, 7", "h8, a1, -7, -7", "e2, e4, 0, 2", "e7, e5, 0, -2", "b1, c3, 1, 2", "g1, f3, -1, 2"})
        @DisplayName("fileDifference y rankDifference tienen signo")
        void signed_differences(String from, String to, int files, int ranks) {
            Move move = move(from, to);

            assertEquals(files, move.fileDifference());
            assertEquals(ranks, move.rankDifference());
        }

        @ParameterizedTest(name = "{0} -> {1}: columnas {2}, filas {3}")
        @CsvSource({"a1, h8, 7, 7", "h8, a1, 7, 7", "e7, e5, 0, 2", "g1, f3, 1, 2"})
        @DisplayName("fileDistance y rankDistance son valores absolutos")
        void absolute_distances(String from, String to, int files, int ranks) {
            Move move = move(from, to);

            assertEquals(files, move.fileDistance());
            assertEquals(ranks, move.rankDistance());
        }
    }

    @Nested
    @DisplayName("Formas de movimiento")
    class Shapes {

        @ParameterizedTest(name = "{0} -> {1}")
        @CsvSource({"a1, h1", "h4, b4"})
        @DisplayName("horizontal: misma fila")
        void horizontal(String from, String to) {
            Move move = move(from, to);

            assertTrue(move.isHorizontal());
            assertFalse(move.isVertical());
            assertTrue(move.isStraight());
        }

        @ParameterizedTest(name = "{0} -> {1}")
        @CsvSource({"a1, a8", "d7, d2"})
        @DisplayName("vertical: misma columna")
        void vertical(String from, String to) {
            Move move = move(from, to);

            assertTrue(move.isVertical());
            assertFalse(move.isHorizontal());
            assertTrue(move.isStraight());
        }

        @ParameterizedTest(name = "{0} -> {1}")
        @CsvSource({"a1, h8", "h1, a8", "d4, f2", "c6, b7"})
        @DisplayName("diagonal: misma distancia en columnas y filas")
        void diagonal(String from, String to) {
            Move move = move(from, to);

            assertTrue(move.isDiagonal());
            assertFalse(move.isStraight());
        }

        @Test
        @DisplayName("un movimiento en L no es recto ni diagonal")
        void l_shape_is_neither_straight_nor_diagonal() {
            Move move = move("b1", "c3");

            assertFalse(move.isStraight());
            assertFalse(move.isDiagonal());
        }

        @ParameterizedTest(name = "{0} -> {1}")
        @CsvSource({"g1, f3", "g1, h3", "g1, e2", "d4, b5", "d4, c6", "d4, e6", "d4, f5", "d4, f3", "d4, e2", "d4, c2", "d4, b3"})
        @DisplayName("isLShape es cierto en los ocho saltos de caballo")
        void l_shape(String from, String to) {
            assertTrue(move(from, to).isLShape());
        }

        @ParameterizedTest(name = "{0} -> {1}")
        @CsvSource({"d4, d6", "d4, f6", "d4, e5", "d4, g5"})
        @DisplayName("isLShape es falso en otros saltos")
        void not_l_shape(String from, String to) {
            assertFalse(move(from, to).isLShape());
        }
    }

    @Nested
    @DisplayName("Pasos")
    class Steps {

        @ParameterizedTest(name = "{0} -> {1}")
        @CsvSource({"e4, e5", "e4, f5", "e4, f4", "e4, f3", "e4, e3", "e4, d3", "e4, d4", "e4, d5"})
        @DisplayName("isSingleStep es cierto en las ocho casillas vecinas")
        void single_step(String from, String to) {
            assertTrue(move(from, to).isSingleStep());
        }

        @ParameterizedTest(name = "{0} -> {1}")
        @CsvSource({"e4, e6", "e4, g4", "e4, g6", "e4, f6"})
        @DisplayName("isSingleStep es falso a más de una casilla")
        void not_single_step(String from, String to) {
            assertFalse(move(from, to).isSingleStep());
        }

        @Test
        @DisplayName("pasos rectos hacia arriba y hacia abajo")
        void straight_steps() {
            assertTrue(move("e2", "e3").isSingleStepUpwards());
            assertFalse(move("e2", "e3").isSingleStepDownwards());
            assertTrue(move("e7", "e6").isSingleStepDownwards());
            assertFalse(move("e7", "e6").isSingleStepUpwards());
        }

        @Test
        @DisplayName("pasos dobles hacia arriba y hacia abajo")
        void double_steps() {
            assertTrue(move("e2", "e4").isDoubleStepUpwards());
            assertTrue(move("e7", "e5").isDoubleStepDownwards());
            assertTrue(move("e2", "e4").isDoubleStep());
            assertTrue(move("e7", "e5").isDoubleStep());
            assertFalse(move("e2", "f4").isDoubleStep());
            assertFalse(move("e2", "e3").isDoubleStep());
        }

        @Test
        @DisplayName("pasos diagonales hacia arriba y hacia abajo")
        void diagonal_steps() {
            assertTrue(move("e4", "d5").isDiagonalSingleStepUpwards());
            assertTrue(move("e4", "f5").isDiagonalSingleStepUpwards());
            assertTrue(move("e5", "d4").isDiagonalSingleStepDownwards());
            assertTrue(move("e5", "f4").isDiagonalSingleStepDownwards());
            assertFalse(move("e4", "e5").isDiagonalSingleStepUpwards());
            assertFalse(move("e4", "d5").isDiagonalSingleStepDownwards());
        }
    }
}
