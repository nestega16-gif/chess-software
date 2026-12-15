package test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import software.ulpgc.chess.Infraestructure.adapters.FenBoardDeserializer;
import software.ulpgc.chess.Infraestructure.adapters.FenBoardSerializer;
import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.board.File;
import software.ulpgc.chess.architecture.model.board.PieceType;
import software.ulpgc.chess.architecture.model.board.Rank;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Tests para FenBoardSerializer")
public class FenBoardSerializerTest {

    private FenBoardSerializer serializer;

    @BeforeEach
    void setUp() {
        serializer = new FenBoardSerializer();
    }

    // -------------------------------------------------------------------------
    // Helper: construye un Board a partir de entradas clave-valor
    // -------------------------------------------------------------------------

    private static Board boardWith(Map<Square, PieceType> pieces) {
        return new Board(pieces);
    }

    private static Board emptyBoard() {
        return boardWith(new HashMap<>());
    }

    private static Square square(char fileChar, int rankNum) {
        File file = switch (Character.toLowerCase(fileChar)) {
            case 'a' -> File.A;
            case 'b' -> File.B;
            case 'c' -> File.C;
            case 'd' -> File.D;
            case 'e' -> File.E;
            case 'f' -> File.F;
            case 'g' -> File.G;
            case 'h' -> File.H;
            default -> throw new IllegalArgumentException("Columna inválida: " + fileChar);
        };
        Rank rank = switch (rankNum) {
            case 1 -> Rank.R1;
            case 2 -> Rank.R2;
            case 3 -> Rank.R3;
            case 4 -> Rank.R4;
            case 5 -> Rank.R5;
            case 6 -> Rank.R6;
            case 7 -> Rank.R7;
            case 8 -> Rank.R8;
            default -> throw new IllegalArgumentException("Fila inválida: " + rankNum);
        };
        return new Square(file, rank);
    }

    // =========================================================================
    // Tableros vacíos y básicos
    // =========================================================================

    @Nested
    @DisplayName("Tableros vacíos y básicos")
    class BasicBoards {

        @Test
        @DisplayName("Debe serializar un tablero completamente vacío como '8/8/8/8/8/8/8/8'")
        void should_serialize_empty_board() {
            String result = serializer.serialize(emptyBoard());

            assertEquals("8/8/8/8/8/8/8/8", result);
        }

        @Test
        @DisplayName("Debe retornar una cadena no nula para cualquier tablero")
        void should_never_return_null() {
            String result = serializer.serialize(emptyBoard());

            assertNotNull(result);
        }

        @Test
        @DisplayName("Debe contener exactamente 7 separadores '/' en el resultado")
        void should_contain_exactly_seven_slashes() {
            String result = serializer.serialize(emptyBoard());

            long slashCount = result.chars().filter(c -> c == '/').count();
            assertEquals(7, slashCount, "Un FEN de tablero siempre tiene exactamente 7 '/'");
        }

        @Test
        @DisplayName("Debe serializar un tablero con una sola pieza (rey blanco en e1)")
        void should_serialize_single_piece_white_king_e1() {
            Map<Square, PieceType> pieces = new HashMap<>();
            pieces.put(square('e', 1), PieceType.WhiteKing);
            Board board = boardWith(pieces);

            String result = serializer.serialize(board);

            assertEquals("8/8/8/8/8/8/8/4K3", result);
        }

        @Test
        @DisplayName("Debe serializar una pieza en la esquina a8")
        void should_serialize_piece_at_corner_a8() {
            Map<Square, PieceType> pieces = new HashMap<>();
            pieces.put(square('a', 8), PieceType.BlackRook);
            Board board = boardWith(pieces);

            String result = serializer.serialize(board);

            assertEquals("r7/8/8/8/8/8/8/8", result);
        }

        @Test
        @DisplayName("Debe serializar una pieza en la esquina h8")
        void should_serialize_piece_at_corner_h8() {
            Map<Square, PieceType> pieces = new HashMap<>();
            pieces.put(square('h', 8), PieceType.BlackRook);
            Board board = boardWith(pieces);

            String result = serializer.serialize(board);

            assertEquals("7r/8/8/8/8/8/8/8", result);
        }

        @Test
        @DisplayName("Debe serializar una pieza en la esquina a1")
        void should_serialize_piece_at_corner_a1() {
            Map<Square, PieceType> pieces = new HashMap<>();
            pieces.put(square('a', 1), PieceType.WhiteRook);
            Board board = boardWith(pieces);

            String result = serializer.serialize(board);

            assertEquals("8/8/8/8/8/8/8/R7", result);
        }

        @Test
        @DisplayName("Debe serializar una pieza en la esquina h1")
        void should_serialize_piece_at_corner_h1() {
            Map<Square, PieceType> pieces = new HashMap<>();
            pieces.put(square('h', 1), PieceType.WhiteRook);
            Board board = boardWith(pieces);

            String result = serializer.serialize(board);

            assertEquals("8/8/8/8/8/8/8/7R", result);
        }

        @Test
        @DisplayName("Debe serializar las cuatro esquinas correctamente (r6r/8/8/8/8/8/8/R6R)")
        void should_serialize_pieces_at_all_four_corners() {
            Map<Square, PieceType> pieces = new HashMap<>();
            pieces.put(square('a', 8), PieceType.BlackRook);
            pieces.put(square('h', 8), PieceType.BlackRook);
            pieces.put(square('a', 1), PieceType.WhiteRook);
            pieces.put(square('h', 1), PieceType.WhiteRook);
            Board board = boardWith(pieces);

            String result = serializer.serialize(board);

            assertEquals("r6r/8/8/8/8/8/8/R6R", result);
        }
    }

    // =========================================================================
    // Posición inicial estándar
    // =========================================================================

    @Nested
    @DisplayName("Posición inicial estándar")
    class InitialPosition {

        private static final String INITIAL_FEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR";

        @Test
        @DisplayName("Debe serializar la posición inicial de Board.initialBoard() correctamente")
        void should_serialize_initial_board() {
            String result = serializer.serialize(Board.initialBoard());

            assertEquals(INITIAL_FEN, result);
        }

        @Test
        @DisplayName("Debe serializar las piezas mayores negras en la fila 8 correctamente")
        void should_serialize_black_major_pieces_on_rank_8() {
            String result = serializer.serialize(Board.initialBoard());

            String rank8 = result.split("/")[0];
            assertEquals("rnbqkbnr", rank8);
        }

        @Test
        @DisplayName("Debe serializar los peones negros en la fila 7 correctamente")
        void should_serialize_black_pawns_on_rank_7() {
            String result = serializer.serialize(Board.initialBoard());

            String rank7 = result.split("/")[1];
            assertEquals("pppppppp", rank7);
        }

        @Test
        @DisplayName("Debe serializar las filas intermedias (3-6) como '8' en la posición inicial")
        void should_serialize_empty_intermediate_ranks() {
            String result = serializer.serialize(Board.initialBoard());
            String[] ranks = result.split("/");

            for (int i = 2; i <= 5; i++)
                assertEquals("8", ranks[i], "La fila " + (8 - i) + " debe ser '8'");
        }

        @Test
        @DisplayName("Debe serializar los peones blancos en la fila 2 correctamente")
        void should_serialize_white_pawns_on_rank_2() {
            String result = serializer.serialize(Board.initialBoard());

            String rank2 = result.split("/")[6];
            assertEquals("PPPPPPPP", rank2);
        }

        @Test
        @DisplayName("Debe serializar las piezas mayores blancas en la fila 1 correctamente")
        void should_serialize_white_major_pieces_on_rank_1() {
            String result = serializer.serialize(Board.initialBoard());

            String rank1 = result.split("/")[7];
            assertEquals("RNBQKBNR", rank1);
        }
    }

    // =========================================================================
    // Símbolo FEN de cada tipo de pieza
    // =========================================================================

    @Nested
    @DisplayName("Símbolo FEN de cada tipo de pieza")
    class PieceSymbolMapping {

        @ParameterizedTest(name = "Pieza {0} → símbolo ''{1}'' en a8")
        @CsvSource({
                "WhitePawn,   P",
                "WhiteRook,   R",
                "WhiteKnight, N",
                "WhiteBishop, B",
                "WhiteQueen,  Q",
                "WhiteKing,   K",
                "BlackPawn,   p",
                "BlackRook,   r",
                "BlackKnight, n",
                "BlackBishop, b",
                "BlackQueen,  q",
                "BlackKing,   k"
        })
        @DisplayName("Debe usar el símbolo FEN correcto para cada tipo de pieza")
        void should_use_correct_fen_symbol_for_each_piece(String pieceName, char expectedSymbol) {
            Map<Square, PieceType> pieces = new HashMap<>();
            pieces.put(square('a', 8), PieceType.valueOf(pieceName.trim()));
            Board board = boardWith(pieces);

            String result = serializer.serialize(board);

            // El símbolo de la pieza debe aparecer como el primer carácter de la fila 8
            assertEquals(expectedSymbol, result.charAt(0),
                    "El primer carácter del FEN debe ser el símbolo de la pieza en a8");
        }
    }

    // =========================================================================
    // Agrupación correcta de casillas vacías consecutivas
    // =========================================================================

    @Nested
    @DisplayName("Agrupación de casillas vacías consecutivas")
    class EmptySquareGrouping {

        @Test
        @DisplayName("Debe agrupar 8 casillas vacías en '8'")
        void should_group_eight_empty_squares() {
            String result = serializer.serialize(emptyBoard());

            String rank8 = result.split("/")[0];
            assertEquals("8", rank8);
        }

        @Test
        @DisplayName("Debe agrupar las casillas vacías antes de una pieza (4K3 → rey en e1)")
        void should_group_empty_squares_before_piece() {
            Map<Square, PieceType> pieces = new HashMap<>();
            pieces.put(square('e', 1), PieceType.WhiteKing);
            Board board = boardWith(pieces);

            String result = serializer.serialize(board);

            String rank1 = result.split("/")[7];
            assertEquals("4K3", rank1);
        }

        @Test
        @DisplayName("Debe agrupar las casillas vacías después de una pieza (K7 → rey en a8)")
        void should_group_empty_squares_after_piece() {
            Map<Square, PieceType> pieces = new HashMap<>();
            pieces.put(square('a', 8), PieceType.WhiteKing);
            Board board = boardWith(pieces);

            String result = serializer.serialize(board);

            String rank8 = result.split("/")[0];
            assertEquals("K7", rank8);
        }

        @Test
        @DisplayName("Debe agrupar casillas vacías entre piezas (r6r)")
        void should_group_empty_squares_between_pieces() {
            Map<Square, PieceType> pieces = new HashMap<>();
            pieces.put(square('a', 8), PieceType.BlackRook);
            pieces.put(square('h', 8), PieceType.BlackRook);
            Board board = boardWith(pieces);

            String result = serializer.serialize(board);

            String rank8 = result.split("/")[0];
            assertEquals("r6r", rank8);
        }

        @Test
        @DisplayName("Debe agrupar correctamente vacíos alternados con piezas (1p1p1p1p)")
        void should_group_alternating_empty_and_piece() {
            Map<Square, PieceType> pieces = new HashMap<>();
            pieces.put(square('b', 8), PieceType.BlackPawn);
            pieces.put(square('d', 8), PieceType.BlackPawn);
            pieces.put(square('f', 8), PieceType.BlackPawn);
            pieces.put(square('h', 8), PieceType.BlackPawn);
            Board board = boardWith(pieces);

            String result = serializer.serialize(board);

            String rank8 = result.split("/")[0];
            assertEquals("1p1p1p1p", rank8);
        }

        @Test
        @DisplayName("Debe agrupar correctamente piezas alternadas con vacíos (p1p1p1p1)")
        void should_group_piece_then_alternating_empty() {
            Map<Square, PieceType> pieces = new HashMap<>();
            pieces.put(square('a', 8), PieceType.BlackPawn);
            pieces.put(square('c', 8), PieceType.BlackPawn);
            pieces.put(square('e', 8), PieceType.BlackPawn);
            pieces.put(square('g', 8), PieceType.BlackPawn);
            Board board = boardWith(pieces);

            String result = serializer.serialize(board);

            String rank8 = result.split("/")[0];
            assertEquals("p1p1p1p1", rank8);
        }
    }

    // =========================================================================
    // Orden de filas: de rank 8 (arriba) a rank 1 (abajo)
    // =========================================================================

    @Nested
    @DisplayName("Orden de filas en el FEN (rank 8 → rank 1)")
    class RankOrder {

        @Test
        @DisplayName("Una pieza en rank 8 debe aparecer en la primera sección del FEN")
        void should_place_rank8_piece_first() {
            Map<Square, PieceType> pieces = new HashMap<>();
            pieces.put(square('a', 8), PieceType.BlackKing);
            Board board = boardWith(pieces);

            String result = serializer.serialize(board);

            assertEquals("k7", result.split("/")[0]);
        }

        @Test
        @DisplayName("Una pieza en rank 1 debe aparecer en la última sección del FEN")
        void should_place_rank1_piece_last() {
            Map<Square, PieceType> pieces = new HashMap<>();
            pieces.put(square('a', 1), PieceType.WhiteKing);
            Board board = boardWith(pieces);

            String result = serializer.serialize(board);

            assertEquals("K7", result.split("/")[7]);
        }

        @Test
        @DisplayName("Piezas en distintas filas deben aparecer en el orden correcto")
        void should_order_ranks_correctly() {
            Map<Square, PieceType> pieces = new HashMap<>();
            pieces.put(square('a', 8), PieceType.BlackRook);   // rank 8 → sección 0
            pieces.put(square('a', 4), PieceType.WhiteQueen);  // rank 4 → sección 4
            pieces.put(square('a', 1), PieceType.WhiteRook);   // rank 1 → sección 7
            Board board = boardWith(pieces);

            String[] ranks = serializer.serialize(board).split("/");

            assertEquals("r7", ranks[0]);
            assertEquals("Q7", ranks[4]);
            assertEquals("R7", ranks[7]);
        }
    }

    // =========================================================================
    // Posiciones de medio juego
    // =========================================================================

    @Nested
    @DisplayName("Posiciones de medio juego")
    class MidgamePositions {

        @Test
        @DisplayName("Debe serializar correctamente la posición tras 1. e4")
        void should_serialize_position_after_e4() {
            // Posición inicial con el peón de e2 movido a e4
            Board board = Board.initialBoard().move("e2", "e4");

            String result = serializer.serialize(board);

            assertEquals("rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR", result);
        }

        @Test
        @DisplayName("Debe serializar correctamente la posición tras 1. e4 e5")
        void should_serialize_position_after_e4_e5() {
            Board board = Board.initialBoard()
                    .move("e2", "e4")
                    .move("e7", "e5");

            String result = serializer.serialize(board);

            assertEquals("rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR", result);
        }

        @Test
        @DisplayName("Debe serializar correctamente la posición tras 1. e4 e5 2. Nf3")
        void should_serialize_position_after_e4_e5_Nf3() {
            Board board = Board.initialBoard()
                    .move("e2", "e4")
                    .move("e7", "e5")
                    .move("g1", "f3");

            String result = serializer.serialize(board);

            assertEquals("rnbqkbnr/pppp1ppp/8/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R", result);
        }

        @Test
        @DisplayName("Debe serializar correctamente un tablero con solo los dos reyes")
        void should_serialize_two_kings_only() {
            Map<Square, PieceType> pieces = new HashMap<>();
            pieces.put(square('e', 8), PieceType.BlackKing);
            pieces.put(square('e', 1), PieceType.WhiteKing);
            Board board = boardWith(pieces);

            String result = serializer.serialize(board);

            assertEquals("4k3/8/8/8/8/8/8/4K3", result);
        }
    }

    // =========================================================================
    // Inverso del deserializador (round-trip)
    // =========================================================================

    @Nested
    @DisplayName("Round-trip: serialize ∘ deserialize = identidad")
    class RoundTrip {

        @ParameterizedTest(name = "FEN: {0}")
        @CsvSource({
                "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR",
                "8/8/8/8/8/8/8/8",
                "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR",
                "r6r/8/8/8/8/8/8/R6R",
                "4k3/8/8/8/8/8/8/4K3"
        })
        @DisplayName("Debe serializar correctamente FENs conocidos provenientes del deserializador")
        void should_serialize_known_fen_strings(String expectedFen) {
            FenBoardDeserializer deserializer =
                    new FenBoardDeserializer();
            Board board = deserializer.deserialize(expectedFen);

            String result = serializer.serialize(board);

            assertEquals(expectedFen, result,
                    "serialize(deserialize(fen)) debe devolver el mismo FEN");
        }
    }
}
