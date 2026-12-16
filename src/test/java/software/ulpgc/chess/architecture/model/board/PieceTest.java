package software.ulpgc.chess.architecture.model.board;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import software.ulpgc.chess.architecture.model.Color;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Piece")
class PieceTest {

    @Nested
    @DisplayName("from (notación FEN: mayúscula = blanca, minúscula = negra)")
    class From {

        @ParameterizedTest(name = "''{0}'' -> {1} {2}")
        @CsvSource({
                "P, Pawn, White", "R, Rook, White", "N, Knight, White",
                "B, Bishop, White", "Q, Queen, White", "K, King, White",
                "p, Pawn, Black", "r, Rook, Black", "n, Knight, Black",
                "b, Bishop, Black", "q, Queen, Black", "k, King, Black"
        })
        @DisplayName("crea la pieza con su tipo y color")
        void should_create_piece_from_symbol(String symbol, PieceType type, Color color) {
            assertEquals(new Piece(type, color), Piece.from(symbol));
        }
    }

    @Nested
    @DisplayName("Consultas de tipo")
    class TypeQueries {

        @Test
        @DisplayName("solo es cierta la consulta de su propio tipo")
        void should_answer_only_its_own_type() {
            Piece knight = Piece.from("N");

            assertTrue(knight.isKnight());
            assertFalse(knight.isPawn());
            assertFalse(knight.isRook());
            assertFalse(knight.isBishop());
            assertFalse(knight.isQueen());
            assertFalse(knight.isKing());
        }

        @ParameterizedTest(name = "''{0}''")
        @CsvSource({"P", "R", "N", "B", "Q", "K"})
        @DisplayName("cada tipo responde true a su consulta")
        void should_answer_true_for_each_type(String symbol) {
            Piece piece = Piece.from(symbol);
            boolean expected = switch (piece.type()) {
                case Pawn -> piece.isPawn();
                case Rook -> piece.isRook();
                case Knight -> piece.isKnight();
                case Bishop -> piece.isBishop();
                case Queen -> piece.isQueen();
                case King -> piece.isKing();
            };
            assertTrue(expected);
        }
    }

    @Nested
    @DisplayName("Consultas de color")
    class ColorQueries {

        @Test
        @DisplayName("una pieza blanca es blanca y no negra")
        void white_piece() {
            Piece piece = Piece.from("Q");

            assertTrue(piece.isWhite());
            assertFalse(piece.isBlack());
        }

        @Test
        @DisplayName("una pieza negra es negra y no blanca")
        void black_piece() {
            Piece piece = Piece.from("q");

            assertTrue(piece.isBlack());
            assertFalse(piece.isWhite());
        }
    }
}
