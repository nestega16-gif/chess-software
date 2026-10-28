package test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import software.ulpgc.chess.Infraestructure.adapters.FenPositionDeserializer;
import software.ulpgc.chess.Infraestructure.adapters.FenPositionSerializer;
import software.ulpgc.chess.architecture.domain.game.Position;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Tests para FenPositionSerializer")
public class FenPositionSerializerTest {

    private FenPositionSerializer serializer;

    @BeforeEach
    void setUp() {
        serializer = new FenPositionSerializer();
    }

    // -------------------------------------------------------------------------
    // Helper: construye un Position a partir de un FEN completo
    // -------------------------------------------------------------------------

    private static Position position(String fen) {
        return new FenPositionDeserializer().deserialize(fen);
    }

    /** Devuelve la parte del tablero (todo antes del primer espacio). */
    private static String boardPart(String serialized) {
        return serialized.split(" ")[0];
    }

    /** Devuelve la parte del status (todo a partir del primer espacio, inclusive). */
    private static String statusPart(String serialized) {
        int firstSpace = serialized.indexOf(' ');
        return serialized.substring(firstSpace + 1);
    }

    // =========================================================================
    // Estructura general
    // =========================================================================

    @Nested
    @DisplayName("Estructura general del string serializado")
    class GeneralStructure {

        @Test
        @DisplayName("Debe retornar una cadena no nula para la posición inicial")
        void should_not_return_null() {
            String result = serializer.serialize(position("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"));

            assertNotNull(result);
        }

        @Test
        @DisplayName("Debe separar el tablero y el status con exactamente un espacio")
        void should_separate_board_and_status_with_one_space() {
            String fen = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";
            String result = serializer.serialize(position(fen));
            String board = boardPart(result);

            // El tablero no contiene espacios; lo que sigue al primer espacio es el status
            assertFalse(board.contains(" "), "La parte del tablero no debe contener espacios");
        }

        @Test
        @DisplayName("Debe contener exactamente 7 '/' en la parte del tablero")
        void should_contain_seven_slashes_in_board_part() {
            String result = serializer.serialize(position("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"));
            String board = boardPart(result);

            long slashCount = board.chars().filter(c -> c == '/').count();
            assertEquals(7, slashCount);
        }

        @Test
        @DisplayName("Debe contener exactamente 4 espacios en la parte del status")
        void should_contain_four_spaces_in_status_part() {
            String result = serializer.serialize(position("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"));
            String status = statusPart(result);

            long spaceCount = status.chars().filter(c -> c == ' ').count();
            assertEquals(4, spaceCount, "El status siempre tiene 5 campos (4 espacios)");
        }
    }

    // =========================================================================
    // Posición inicial estándar
    // =========================================================================

    @Nested
    @DisplayName("Posición inicial estándar")
    class InitialPosition {

        private static final String INITIAL_FEN =
                "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";

        @Test
        @DisplayName("Debe serializar la posición inicial completa correctamente")
        void should_serialize_full_initial_position() {
            String result = serializer.serialize(position(INITIAL_FEN));

            assertEquals(INITIAL_FEN, result);
        }

        @Test
        @DisplayName("Debe serializar la parte del tablero de la posición inicial correctamente")
        void should_serialize_initial_board_part() {
            String result = serializer.serialize(position(INITIAL_FEN));

            assertEquals("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR", boardPart(result));
        }

        @Test
        @DisplayName("Debe serializar la parte del status de la posición inicial correctamente")
        void should_serialize_initial_status_part() {
            String result = serializer.serialize(position(INITIAL_FEN));

            assertEquals("w KQkq - 0 1", statusPart(result));
        }
    }

    // =========================================================================
    // Parte del tablero — posiciones conocidas
    // =========================================================================

    @Nested
    @DisplayName("Parte del tablero en posiciones conocidas")
    class BoardPart {

        @Test
        @DisplayName("Debe serializar correctamente el tablero tras 1. e4")
        void should_serialize_board_after_e4() {
            String fen = "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e6 0 1";
            String result = serializer.serialize(position(fen));

            assertEquals("rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR", boardPart(result));
        }

        @Test
        @DisplayName("Debe serializar correctamente el tablero tras 1. e4 e5")
        void should_serialize_board_after_e4_e5() {
            String fen = "rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR w KQkq e3 0 2";
            String result = serializer.serialize(position(fen));

            assertEquals("rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR", boardPart(result));
        }

        @Test
        @DisplayName("Debe serializar correctamente un tablero vacío")
        void should_serialize_empty_board() {
            String fen = "8/8/8/8/8/8/8/8 w - - 0 1";
            String result = serializer.serialize(position(fen));

            assertEquals("8/8/8/8/8/8/8/8", boardPart(result));
        }

        @Test
        @DisplayName("Debe serializar correctamente un final de dos reyes")
        void should_serialize_two_kings_endgame_board() {
            String fen = "4k3/8/8/8/8/8/8/4K3 w - - 0 55";
            String result = serializer.serialize(position(fen));

            assertEquals("4k3/8/8/8/8/8/8/4K3", boardPart(result));
        }
    }

    // =========================================================================
    // Parte del status — campos individuales
    // =========================================================================

    @Nested
    @DisplayName("Parte del status en posiciones conocidas")
    class StatusPart {

        @Test
        @DisplayName("Debe serializar correctamente el status tras 1. e4 (turno negro, en passant e6)")
        void should_serialize_status_after_e4() {
            String fen = "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e6 0 1";
            String result = serializer.serialize(position(fen));

            assertEquals("b KQkq e6 0 1", statusPart(result));
        }

        @Test
        @DisplayName("Debe serializar correctamente el status sin enroques ni en passant")
        void should_serialize_status_no_castling_no_en_passant() {
            String fen = "4k3/8/8/8/8/8/8/4K3 w - - 10 55";
            String result = serializer.serialize(position(fen));

            assertEquals("w - - 10 55", statusPart(result));
        }

        @Test
        @DisplayName("Debe serializar correctamente el status con enroques parciales y en passant")
        void should_serialize_status_partial_castling_and_en_passant() {
            String fen = "r1bqkb1r/pppp1ppp/2n2n2/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R w Qk d3 3 15";
            String result = serializer.serialize(position(fen));

            assertEquals("w Qk d3 3 15", statusPart(result));
        }
    }

    // =========================================================================
    // Round-trip: serialize ∘ deserialize = identidad
    // =========================================================================

    @Nested
    @DisplayName("Round-trip: serialize ∘ deserialize = identidad")
    class RoundTrip {

        @ParameterizedTest(name = "FEN: ''{0}''")
        @CsvSource({
                "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1",
                "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e6 0 1",
                "rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR w KQkq e3 0 2",
                "rnbqkbnr/pppp1ppp/8/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R b KQkq - 1 2",
                "r1bqkb1r/pppp1ppp/2n2n2/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R w KQkq - 2 3",
                "8/8/8/8/8/8/8/8 w - - 0 1",
                "4k3/8/8/8/8/8/8/4K3 w - - 0 55",
                "r6r/8/8/8/8/8/8/R6R b - - 5 10"
        })
        @DisplayName("serialize(deserialize(fen)) debe devolver el FEN original exacto")
        void should_round_trip_full_fen(String expectedFen) {
            String result = serializer.serialize(position(expectedFen));

            assertEquals(expectedFen, result,
                    "serialize(deserialize(fen)) debe reproducir el FEN completo");
        }
    }
}
