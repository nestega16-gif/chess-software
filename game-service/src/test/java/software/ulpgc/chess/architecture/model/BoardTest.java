package software.ulpgc.chess.architecture.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import software.ulpgc.chess.architecture.model.board.File;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Rank;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Board")
class BoardTest {

    private Board initial;

    @BeforeEach
    void setUp() {
        initial = Board.initialBoard();
    }

    /**
     * Tablero con las piezas indicadas como pares "casilla", "símbolo FEN".
     * Usa un mapa inmutable, como el tablero inicial: Board no debe depender
     * de que el mapa que recibe se pueda modificar.
     */
    private static Board board(String... squaresAndSymbols) {
        Map<Square, Piece> pieces = new HashMap<>();
        for (int i = 0; i < squaresAndSymbols.length; i += 2)
            pieces.put(Square.from(squaresAndSymbols[i]), Piece.from(squaresAndSymbols[i + 1]));
        return new Board(Map.copyOf(pieces));
    }

    @Nested
    @DisplayName("Tablero inicial")
    class InitialBoard {

        @Test
        @DisplayName("tiene 32 piezas")
        void should_have_32_pieces() {
            assertEquals(32, initial.pieces().size());
        }

        @ParameterizedTest(name = "{0}: ''{1}''")
        @CsvSource({
                "a1, R", "b1, N", "c1, B", "d1, Q", "e1, K", "f1, B", "g1, N", "h1, R",
                "a8, r", "b8, n", "c8, b", "d8, q", "e8, k", "f8, b", "g8, n", "h8, r"
        })
        @DisplayName("coloca las piezas mayores y menores")
        void should_place_back_ranks(String square, String symbol) {
            assertEquals(Piece.from(symbol), initial.pieceAt(square));
        }

        @ParameterizedTest(name = "columna {0}")
        @ValueSource(strings = {"a", "b", "c", "d", "e", "f", "g", "h"})
        @DisplayName("coloca los peones en las filas 2 y 7")
        void should_place_pawns(String file) {
            assertEquals(Piece.from("P"), initial.pieceAt(file + "2"));
            assertEquals(Piece.from("p"), initial.pieceAt(file + "7"));
        }

        @ParameterizedTest(name = "fila {0}")
        @ValueSource(strings = {"3", "4", "5", "6"})
        @DisplayName("deja vacías las filas centrales")
        void should_leave_middle_ranks_empty(String rank) {
            for (String file : new String[]{"a", "b", "c", "d", "e", "f", "g", "h"})
                assertNull(initial.pieceAt(file + rank), file + rank + " debería estar vacía");
        }
    }

    @Nested
    @DisplayName("pieceAt")
    class PieceAt {

        @Test
        @DisplayName("las tres sobrecargas devuelven la misma pieza")
        void overloads_are_equivalent() {
            Piece expected = Piece.from("K");

            assertEquals(expected, initial.pieceAt("e1"));
            assertEquals(expected, initial.pieceAt(Square.from("e1")));
            assertEquals(expected, initial.pieceAt(File.E, Rank.R1));
        }

        @Test
        @DisplayName("devuelve null en una casilla vacía")
        void empty_square() {
            assertNull(initial.pieceAt("e4"));
        }
    }

    @Nested
    @DisplayName("move")
    class MovePiece {

        @Test
        @DisplayName("lleva la pieza al destino y vacía el origen")
        void should_move_piece() {
            Board result = initial.move("e2", "e4");

            assertEquals(Piece.from("P"), result.pieceAt("e4"));
            assertNull(result.pieceAt("e2"));
            assertEquals(32, result.pieces().size());
        }

        @Test
        @DisplayName("las sobrecargas con String, Square y Move son equivalentes")
        void overloads_are_equivalent() {
            Square from = Square.from("g1");
            Square to = Square.from("f3");

            Board byString = Board.initialBoard().move("g1", "f3");
            Board bySquare = Board.initialBoard().move(from, to);
            Board byMove = Board.initialBoard().move(new Move(from, to));

            assertEquals(byString, bySquare);
            assertEquals(byString, byMove);
        }

        @Test
        @DisplayName("al mover a una casilla ocupada, captura la pieza")
        void should_capture() {
            Board result = board("d4", "Q", "d7", "p").move("d4", "d7");

            assertEquals(Piece.from("Q"), result.pieceAt("d7"));
            assertNull(result.pieceAt("d4"));
            assertEquals(1, result.pieces().size());
        }

        @Test
        @DisplayName("no modifica el tablero original")
        void should_not_modify_original() {
            initial.move("e2", "e4");

            assertEquals(Piece.from("P"), initial.pieceAt("e2"));
            assertNull(initial.pieceAt("e4"));
        }

        @Test
        @DisplayName("permite encadenar movimientos")
        void should_chain_moves() {
            Board result = initial.move("e2", "e4").move("e7", "e5");

            assertEquals(Piece.from("P"), result.pieceAt("e4"));
            assertEquals(Piece.from("p"), result.pieceAt("e5"));
        }
    }

    @Nested
    @DisplayName("with / without")
    class WithAndWithout {

        @Test
        @DisplayName("with coloca una pieza en la casilla")
        void with_adds_piece() {
            Board result = board().with(Square.from("d4"), Piece.from("N"));

            assertEquals(Piece.from("N"), result.pieceAt("d4"));
        }

        @Test
        @DisplayName("with sustituye la pieza de una casilla ocupada")
        void with_replaces_piece() {
            Board result = board("d4", "N").with(Square.from("d4"), Piece.from("q"));

            assertEquals(Piece.from("q"), result.pieceAt("d4"));
            assertEquals(1, result.pieces().size());
        }

        @Test
        @DisplayName("without vacía la casilla")
        void without_removes_piece() {
            Board result = board("d4", "N", "e5", "p").without(Square.from("d4"));

            assertNull(result.pieceAt("d4"));
            assertEquals(Piece.from("p"), result.pieceAt("e5"));
        }

        @Test
        @DisplayName("with y without no modifican el tablero original")
        void should_not_modify_original() {
            initial.with(Square.from("e4"), Piece.from("Q"));
            initial.without(Square.from("e1"));

            assertNull(initial.pieceAt("e4"));
            assertEquals(Piece.from("K"), initial.pieceAt("e1"));
        }
    }

    @Nested
    @DisplayName("isPathClear")
    class PathClear {

        @ParameterizedTest(name = "{0} -> {1}")
        @CsvSource({
                "a1, a8", "a8, a1", "a1, h1", "h1, a1",
                "a1, h8", "h8, a1", "h1, a8", "a8, h1",
                "d4, d5", "d4, e5"
        })
        @DisplayName("en un tablero vacío, las líneas rectas y diagonales están libres")
        void straight_and_diagonal_paths_on_empty_board(String from, String to) {
            assertTrue(board().isPathClear(Square.from(from), Square.from(to)));
        }

        @ParameterizedTest(name = "{0} -> {1}")
        @CsvSource({"a1, a3", "d1, d8", "c1, h6", "f1, a6", "a8, a6", "d8, h4"})
        @DisplayName("en el tablero inicial, las piezas propias bloquean el camino")
        void blocked_paths_on_initial_board(String from, String to) {
            assertFalse(initial.isPathClear(Square.from(from), Square.from(to)));
        }

        @Test
        @DisplayName("una pieza en la casilla de destino no bloquea el camino")
        void occupied_destination_does_not_block() {
            assertTrue(board("a1", "R", "a7", "p").isPathClear(Square.from("a1"), Square.from("a7")));
        }

        @Test
        @DisplayName("una pieza en una casilla intermedia bloquea el camino")
        void intermediate_piece_blocks() {
            assertFalse(board("a1", "R", "a4", "p").isPathClear(Square.from("a1"), Square.from("a7")));
        }

        @Test
        @DisplayName("la sobrecarga con Move es equivalente")
        void move_overload() {
            Board board = board("a1", "R", "a4", "p");

            assertFalse(board.isPathClear(new Move(Square.from("a1"), Square.from("a7"))));
            assertTrue(board.isPathClear(new Move(Square.from("a1"), Square.from("a3"))));
        }
    }

    @Nested
    @DisplayName("kingSquare")
    class KingSquare {

        @Test
        @DisplayName("devuelve la casilla del rey de cada color en el tablero inicial")
        void initial_board() {
            assertEquals(Square.from("e1"), initial.kingSquare(Color.White));
            assertEquals(Square.from("e8"), initial.kingSquare(Color.Black));
        }

        @Test
        @DisplayName("encuentra al rey fuera de su casilla inicial")
        void moved_king() {
            Board board = board("g1", "K", "c7", "k");

            assertEquals(Square.from("g1"), board.kingSquare(Color.White));
            assertEquals(Square.from("c7"), board.kingSquare(Color.Black));
        }
    }
}
