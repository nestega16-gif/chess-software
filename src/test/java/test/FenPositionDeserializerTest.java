package test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import software.ulpgc.chess.Infraestructure.adapters.FenPositionDeserializer;
import software.ulpgc.chess.architecture.model.state.CastlingRightsType;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.Color;
import software.ulpgc.chess.architecture.model.board.File;
import software.ulpgc.chess.architecture.model.board.PieceType;
import software.ulpgc.chess.architecture.model.board.Rank;
import software.ulpgc.chess.architecture.model.board.Square;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Tests para FenPositionDeserializer")
public class FenPositionDeserializerTest {

    private FenPositionDeserializer deserializer;

    @BeforeEach
    void setUp() {
        deserializer = new FenPositionDeserializer();
    }

    // -------------------------------------------------------------------------
    // Helper
    // -------------------------------------------------------------------------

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
    // Estructura general del objeto Position
    // =========================================================================

    @Nested
    @DisplayName("Estructura del objeto Position deserializado")
    class PositionStructure {

        @Test
        @DisplayName("Debe retornar un objeto Position no nulo para la posición inicial")
        void should_return_non_null_position_for_initial_fen() {
            String fen = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";
            Position position = deserializer.deserialize(fen);

            assertNotNull(position, "La Position deserializada no debe ser nula");
        }

        @Test
        @DisplayName("Debe retornar un Board no nulo dentro de Position")
        void should_return_non_null_board_inside_position() {
            String fen = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";
            Position position = deserializer.deserialize(fen);

            assertNotNull(position.board(), "El Board dentro de Position no debe ser nulo");
        }

        @Test
        @DisplayName("Debe retornar un GameStatus no nulo dentro de Position")
        void should_return_non_null_game_status_inside_position() {
            String fen = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";
            Position position = deserializer.deserialize(fen);

            assertNotNull(position.gameStatus(), "El GameStatus dentro de Position no debe ser nulo");
        }
    }

    // =========================================================================
    // Posición inicial estándar — board y status integrados
    // =========================================================================

    @Nested
    @DisplayName("Posición inicial estándar (FEN completo)")
    class InitialPosition {

        private static final String INITIAL_FEN =
                "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";

        @Test
        @DisplayName("Debe deserializar exactamente 32 piezas en el tablero inicial")
        void should_deserialize_initial_board_with_32_pieces() {
            Position position = deserializer.deserialize(INITIAL_FEN);

            assertNotNull(position);
            assertEquals(32, position.board().pieces().size(),
                    "El tablero inicial debe contener 32 piezas");
        }

        @Test
        @DisplayName("Debe deserializar el color activo como blancas en la posición inicial")
        void should_deserialize_white_as_active_color_in_initial_position() {
            Position position = deserializer.deserialize(INITIAL_FEN);

            assertNotNull(position);
            assertEquals(Color.White, position.gameStatus().activeColor());
        }

        @Test
        @DisplayName("Debe deserializar los cuatro derechos de enroque en la posición inicial")
        void should_deserialize_all_castling_rights_in_initial_position() {
            Position position = deserializer.deserialize(INITIAL_FEN);

            assertNotNull(position);
            assertEquals(4, position.gameStatus().castlingRights().castlingRightsTypes().size());
        }

        @Test
        @DisplayName("Debe deserializar el en passant como no disponible en la posición inicial")
        void should_deserialize_no_en_passant_in_initial_position() {
            Position position = deserializer.deserialize(INITIAL_FEN);

            assertNotNull(position);
            assertFalse(position.gameStatus().enPassantRights().passantIsAvailable());
        }

        @Test
        @DisplayName("Debe deserializar halfmoveClock como 0 y turno como 1 en la posición inicial")
        void should_deserialize_zero_halfmove_and_turn_one_in_initial_position() {
            Position position = deserializer.deserialize(INITIAL_FEN);

            assertNotNull(position);
            assertEquals(0, position.gameStatus().halfmoveClock());
            assertEquals(1, position.gameStatus().turn());
        }

        @Test
        @DisplayName("Debe colocar correctamente las piezas mayores blancas en la fila 1")
        void should_place_white_major_pieces_on_rank_1() {
            Position position = deserializer.deserialize(INITIAL_FEN);

            assertNotNull(position);
            var pieces = position.board().pieces();

            assertEquals(PieceType.WhiteRook,   pieces.get(square('a', 1)));
            assertEquals(PieceType.WhiteKnight, pieces.get(square('b', 1)));
            assertEquals(PieceType.WhiteBishop, pieces.get(square('c', 1)));
            assertEquals(PieceType.WhiteQueen,  pieces.get(square('d', 1)));
            assertEquals(PieceType.WhiteKing,   pieces.get(square('e', 1)));
            assertEquals(PieceType.WhiteBishop, pieces.get(square('f', 1)));
            assertEquals(PieceType.WhiteKnight, pieces.get(square('g', 1)));
            assertEquals(PieceType.WhiteRook,   pieces.get(square('h', 1)));
        }

        @Test
        @DisplayName("Debe colocar correctamente las piezas mayores negras en la fila 8")
        void should_place_black_major_pieces_on_rank_8() {
            Position position = deserializer.deserialize(INITIAL_FEN);

            assertNotNull(position);
            var pieces = position.board().pieces();

            assertEquals(PieceType.BlackRook,   pieces.get(square('a', 8)));
            assertEquals(PieceType.BlackKnight, pieces.get(square('b', 8)));
            assertEquals(PieceType.BlackBishop, pieces.get(square('c', 8)));
            assertEquals(PieceType.BlackQueen,  pieces.get(square('d', 8)));
            assertEquals(PieceType.BlackKing,   pieces.get(square('e', 8)));
            assertEquals(PieceType.BlackBishop, pieces.get(square('f', 8)));
            assertEquals(PieceType.BlackKnight, pieces.get(square('g', 8)));
            assertEquals(PieceType.BlackRook,   pieces.get(square('h', 8)));
        }
    }

    // =========================================================================
    // Separación correcta entre la parte del tablero y el status
    // =========================================================================

    @Nested
    @DisplayName("Separación correcta entre board y game status")
    class BoardAndStatusSeparation {

        @Test
        @DisplayName("Debe separar correctamente el tablero cuando el FEN tiene espacios en el status")
        void should_split_board_and_status_correctly() {
            // El status contiene múltiples espacios; el tablero nunca debe incluirlos
            String fen = "8/8/8/8/8/8/8/4K3 w - - 0 1";
            Position position = deserializer.deserialize(fen);

            assertNotNull(position);
            assertEquals(1, position.board().pieces().size(),
                    "Solo debe haber 1 pieza (el rey blanco)");
            assertEquals(PieceType.WhiteKing, position.board().pieces().get(square('e', 1)));
        }

        @Test
        @DisplayName("Debe parsear el status correctamente aunque el tablero tenga slashes")
        void should_parse_status_correctly_despite_board_slashes() {
            String fen = "r6r/8/8/8/8/8/8/R6R b - - 5 10";
            Position position = deserializer.deserialize(fen);

            assertNotNull(position);
            // Status
            assertEquals(Color.Black, position.gameStatus().activeColor());
            assertEquals(5,  position.gameStatus().halfmoveClock());
            assertEquals(10, position.gameStatus().turn());
            // Board
            assertEquals(4, position.board().pieces().size());
        }
    }

    // =========================================================================
    // Posiciones de medio juego — integración board + status
    // =========================================================================

    @Nested
    @DisplayName("Posiciones de medio juego")
    class MidgamePositions {

        @Test
        @DisplayName("Debe deserializar correctamente la posición tras 1. e4 (peón en e4, turno negro, en passant en e6)")
        void should_deserialize_position_after_e4() {
            String fen = "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e6 0 1";
            Position position = deserializer.deserialize(fen);

            assertNotNull(position);
            // Board
            assertEquals(PieceType.WhitePawn, position.board().pieces().get(square('e', 4)));
            assertNull(position.board().pieces().get(square('e', 2)),
                    "e2 debe estar vacía tras 1.e4");
            // Status
            assertEquals(Color.Black, position.gameStatus().activeColor());
            assertTrue(position.gameStatus().enPassantRights().passantIsAvailable());
            assertEquals(0, position.gameStatus().halfmoveClock());
            assertEquals(1, position.gameStatus().turn());
        }

        @Test
        @DisplayName("Debe deserializar correctamente una posición de medio juego sin enroques ni en passant")
        void should_deserialize_midgame_no_castling_no_en_passant() {
            // 1. e4 e5 2. Nf3 Nc6 — sin en passant, todos los enroques aún disponibles
            String fen = "r1bqkb1r/pppp1ppp/2n2n2/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R w KQkq - 2 3";
            Position position = deserializer.deserialize(fen);

            assertNotNull(position);
            assertEquals(Color.White, position.gameStatus().activeColor());
            assertFalse(position.gameStatus().enPassantRights().passantIsAvailable());
            assertEquals(4, position.gameStatus().castlingRights().castlingRightsTypes().size());
            assertEquals(2, position.gameStatus().halfmoveClock());
            assertEquals(3, position.gameStatus().turn());
            // Caballo negro en c6
            assertEquals(PieceType.BlackKnight, position.board().pieces().get(square('c', 6)));
            // Caballo blanco en f3
            assertEquals(PieceType.WhiteKnight, position.board().pieces().get(square('f', 3)));
        }

        @Test
        @DisplayName("Debe deserializar correctamente una posición de final de juego con pocos materiales")
        void should_deserialize_endgame_position() {
            // Solo dos reyes y un peón blanco
            String fen = "8/8/8/8/8/4K3/4P3/4k3 w - - 0 55";
            Position position = deserializer.deserialize(fen);

            assertNotNull(position);
            assertEquals(3, position.board().pieces().size());
            assertEquals(PieceType.WhiteKing,  position.board().pieces().get(square('e', 3)));
            assertEquals(PieceType.WhitePawn,  position.board().pieces().get(square('e', 2)));
            assertEquals(PieceType.BlackKing,  position.board().pieces().get(square('e', 1)));
            // Status
            assertEquals(Color.White, position.gameStatus().activeColor());
            assertTrue(position.gameStatus().castlingRights().castlingRightsTypes().isEmpty());
            assertFalse(position.gameStatus().enPassantRights().passantIsAvailable());
            assertEquals(0,  position.gameStatus().halfmoveClock());
            assertEquals(55, position.gameStatus().turn());
        }
    }

    // =========================================================================
    // Variaciones paramétricas del color activo
    // =========================================================================

    @Nested
    @DisplayName("Color activo en el FEN completo")
    class ActiveColorInFullFen {

        @ParameterizedTest(name = "Color activo ''{0}'' debe mapearse a Color.{1}")
        @CsvSource({
                "w, White",
                "b, Black"
        })
        @DisplayName("Debe deserializar correctamente el color activo en el FEN completo")
        void should_deserialize_active_color_correctly(char colorSymbol, String expectedColorName) {
            String fen = "8/8/8/8/8/8/8/8 " + colorSymbol + " - - 0 1";
            Position position = deserializer.deserialize(fen);

            assertNotNull(position);
            assertEquals(Color.valueOf(expectedColorName), position.gameStatus().activeColor());
        }
    }

    // =========================================================================
    // Variaciones paramétricas del turno y halfmove clock
    // =========================================================================

    @Nested
    @DisplayName("Turno y halfmoveClock en el FEN completo")
    class TurnAndHalfmoveInFullFen {

        @ParameterizedTest(name = "halfmoveClock={0}, turn={1}")
        @CsvSource({
                "0,  1",
                "5,  10",
                "10, 42",
                "99, 100"
        })
        @DisplayName("Debe deserializar correctamente halfmoveClock y turno en el FEN completo")
        void should_deserialize_halfmove_and_turn(int halfmove, int turn) {
            String fen = "8/8/8/8/8/8/8/8 w - - " + halfmove + " " + turn;
            Position position = deserializer.deserialize(fen);

            assertNotNull(position);
            assertEquals(halfmove, position.gameStatus().halfmoveClock());
            assertEquals(turn,     position.gameStatus().turn());
        }
    }

    // =========================================================================
    // Derechos de enroque parciales en el FEN completo
    // =========================================================================

    @Nested
    @DisplayName("Derechos de enroque en el FEN completo")
    class CastlingRightsInFullFen {

        @Test
        @DisplayName("Debe deserializar 'KQkq' con los cuatro derechos de enroque en el FEN completo")
        void should_deserialize_all_four_castling_rights() {
            Position position = deserializer.deserialize("8/8/8/8/8/8/8/8 w KQkq - 0 1");

            assertNotNull(position);
            assertEquals(4, position.gameStatus().castlingRights().castlingRightsTypes().size());
            assertTrue(position.gameStatus().castlingRights().castlingRightsTypes()
                    .contains(CastlingRightsType.WhiteKingSide));
            assertTrue(position.gameStatus().castlingRights().castlingRightsTypes()
                    .contains(CastlingRightsType.WhiteQueenSide));
            assertTrue(position.gameStatus().castlingRights().castlingRightsTypes()
                    .contains(CastlingRightsType.BlackKingSide));
            assertTrue(position.gameStatus().castlingRights().castlingRightsTypes()
                    .contains(CastlingRightsType.BlackQueenSide));
        }

        @Test
        @DisplayName("Debe deserializar '-' como ningún derecho de enroque en el FEN completo")
        void should_deserialize_no_castling_rights() {
            Position position = deserializer.deserialize("8/8/8/8/8/8/8/8 w - - 0 1");

            assertNotNull(position);
            assertTrue(position.gameStatus().castlingRights().castlingRightsTypes().isEmpty());
        }

        @Test
        @DisplayName("Debe deserializar 'Kk' con solo los enroques cortos en el FEN completo")
        void should_deserialize_kingside_only_castling_rights() {
            Position position = deserializer.deserialize("8/8/8/8/8/8/8/8 w Kk - 0 1");

            assertNotNull(position);
            var types = position.gameStatus().castlingRights().castlingRightsTypes();
            assertEquals(2, types.size());
            assertTrue(types.contains(CastlingRightsType.WhiteKingSide));
            assertTrue(types.contains(CastlingRightsType.BlackKingSide));
            assertFalse(types.contains(CastlingRightsType.WhiteQueenSide));
            assertFalse(types.contains(CastlingRightsType.BlackQueenSide));
        }
    }

    // =========================================================================
    // En passant en el FEN completo
    // =========================================================================

    @Nested
    @DisplayName("En passant en el FEN completo")
    class EnPassantInFullFen {

        @Test
        @DisplayName("Debe deserializar en passant disponible en e6 dentro de un FEN completo")
        void should_deserialize_en_passant_available_in_full_fen() {
            String fen = "rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e6 0 2";
            Position position = deserializer.deserialize(fen);

            assertNotNull(position);
            assertTrue(position.gameStatus().enPassantRights().passantIsAvailable());
            assertNotNull(position.gameStatus().enPassantRights().square());
        }

        @Test
        @DisplayName("Debe deserializar en passant como no disponible ('-') dentro de un FEN completo")
        void should_deserialize_no_en_passant_in_full_fen() {
            String fen = "8/8/8/8/8/8/8/8 w KQkq - 0 1";
            Position position = deserializer.deserialize(fen);

            assertNotNull(position);
            assertFalse(position.gameStatus().enPassantRights().passantIsAvailable());
            assertNull(position.gameStatus().enPassantRights().square());
        }
    }
}
