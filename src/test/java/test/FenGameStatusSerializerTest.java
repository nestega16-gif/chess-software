package test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import software.ulpgc.chess.adapters.FenGameStatusSerializer;
import software.ulpgc.chess.domain.game.CastlingRights;
import software.ulpgc.chess.domain.game.EnPassantRights;
import software.ulpgc.chess.domain.game.GameStatus;
import software.ulpgc.chess.domain.model.Color;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Tests para FenGameStatusSerializer")
public class FenGameStatusSerializerTest {

    private FenGameStatusSerializer serializer;

    @BeforeEach
    void setUp() {
        serializer = new FenGameStatusSerializer();
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    /** Construye un GameStatus usando los mismos símbolos que acepta FenGameStatusDeserializer. */
    private static GameStatus status(String fen) {
        return new software.ulpgc.chess.adapters.FenGameStatusDeserializer().deserialize(fen);
    }

    /** Devuelve solo el campo N-ésimo (0-based) del resultado serializado. */
    private String field(String serialized, int index) {
        return serialized.split(" ")[index];
    }

    // =========================================================================
    // Estructura general
    // =========================================================================

    @Nested
    @DisplayName("Estructura general del string serializado")
    class GeneralStructure {

        @Test
        @DisplayName("Debe retornar una cadena no nula para el status inicial")
        void should_not_return_null() {
            String result = serializer.serialize(status("w KQkq - 0 1"));

            assertNotNull(result);
        }

        @Test
        @DisplayName("Debe contener exactamente 4 espacios (5 campos) en el resultado")
        void should_contain_exactly_four_spaces() {
            String result = serializer.serialize(status("w KQkq - 0 1"));

            long spaceCount = result.chars().filter(c -> c == ' ').count();
            assertEquals(4, spaceCount, "El status FEN siempre tiene 5 campos separados por 4 espacios");
        }

        @Test
        @DisplayName("Debe serializar el status inicial completo correctamente")
        void should_serialize_initial_status() {
            String result = serializer.serialize(status("w KQkq - 0 1"));

            assertEquals("w KQkq - 0 1", result);
        }
    }

    // =========================================================================
    // Campo 0 — Color activo
    // =========================================================================

    @Nested
    @DisplayName("Color activo (campo 0)")
    class ActiveColor {

        @Test
        @DisplayName("Debe serializar Color.White como 'w'")
        void should_serialize_white_as_w() {
            String result = serializer.serialize(status("w - - 0 1"));

            assertEquals("w", field(result, 0));
        }

        @Test
        @DisplayName("Debe serializar Color.Black como 'b'")
        void should_serialize_black_as_b() {
            String result = serializer.serialize(status("b - - 0 1"));

            assertEquals("b", field(result, 0));
        }

        @ParameterizedTest(name = "Color ''{0}'' → símbolo ''{1}''")
        @CsvSource({
                "w, w",
                "b, b"
        })
        @DisplayName("Debe mapear correctamente el símbolo de color en el campo 0")
        void should_map_color_symbol(char inputSymbol, String expectedSymbol) {
            String result = serializer.serialize(status(inputSymbol + " - - 0 1"));

            assertEquals(expectedSymbol, field(result, 0));
        }
    }

    // =========================================================================
    // Campo 1 — Derechos de enroque
    // =========================================================================

    @Nested
    @DisplayName("Derechos de enroque (campo 1)")
    class CastlingRightsField {

        @Test
        @DisplayName("Debe serializar 'KQkq' cuando están los cuatro derechos de enroque")
        void should_serialize_all_castling_rights() {
            String result = serializer.serialize(status("w KQkq - 0 1"));

            assertEquals("KQkq", field(result, 1));
        }

        @Test
        @DisplayName("Debe serializar '-' cuando no hay derechos de enroque")
        void should_serialize_no_castling_rights_as_dash() {
            String result = serializer.serialize(status("w - - 0 1"));

            assertEquals("-", field(result, 1));
        }

        @Test
        @DisplayName("Debe serializar 'KQ' cuando solo hay derechos de enroque blancos")
        void should_serialize_white_only_castling_rights() {
            String result = serializer.serialize(status("w KQ - 0 1"));

            assertEquals("KQ", field(result, 1));
        }

        @Test
        @DisplayName("Debe serializar 'kq' cuando solo hay derechos de enroque negros")
        void should_serialize_black_only_castling_rights() {
            String result = serializer.serialize(status("b kq - 0 1"));

            assertEquals("kq", field(result, 1));
        }

        @Test
        @DisplayName("Debe serializar 'K' cuando solo hay enroque corto blanco")
        void should_serialize_white_kingside_only() {
            String result = serializer.serialize(status("w K - 0 1"));

            assertEquals("K", field(result, 1));
        }

        @Test
        @DisplayName("Debe serializar 'Q' cuando solo hay enroque largo blanco")
        void should_serialize_white_queenside_only() {
            String result = serializer.serialize(status("w Q - 0 1"));

            assertEquals("Q", field(result, 1));
        }

        @Test
        @DisplayName("Debe serializar 'k' cuando solo hay enroque corto negro")
        void should_serialize_black_kingside_only() {
            String result = serializer.serialize(status("b k - 0 1"));

            assertEquals("k", field(result, 1));
        }

        @Test
        @DisplayName("Debe serializar 'q' cuando solo hay enroque largo negro")
        void should_serialize_black_queenside_only() {
            String result = serializer.serialize(status("b q - 0 1"));

            assertEquals("q", field(result, 1));
        }

        @Test
        @DisplayName("Debe serializar 'Qk' correctamente (enroque largo blanco y corto negro)")
        void should_serialize_partial_castling_rights_Qk() {
            String result = serializer.serialize(status("b Qk - 0 1"));

            assertEquals("Qk", field(result, 1));
        }

        @Test
        @DisplayName("Debe serializar 'Kk' correctamente (enroques cortos de ambos bandos)")
        void should_serialize_partial_castling_rights_Kk() {
            String result = serializer.serialize(status("w Kk - 0 1"));

            assertEquals("Kk", field(result, 1));
        }
    }

    // =========================================================================
    // Campo 2 — En passant
    // =========================================================================

    @Nested
    @DisplayName("En passant (campo 2)")
    class EnPassantField {

        @Test
        @DisplayName("Debe serializar '-' cuando el en passant no está disponible")
        void should_serialize_no_en_passant_as_dash() {
            String result = serializer.serialize(status("w KQkq - 0 1"));

            assertEquals("-", field(result, 2));
        }

        @Test
        @DisplayName("Debe serializar 'e6' cuando el en passant está disponible en e6")
        void should_serialize_en_passant_e6() {
            String result = serializer.serialize(status("b KQkq e6 0 1"));

            assertEquals("e6", field(result, 2));
        }

        @Test
        @DisplayName("Debe serializar 'e3' cuando el en passant está disponible en e3")
        void should_serialize_en_passant_e3() {
            String result = serializer.serialize(status("w KQkq e3 0 2"));

            assertEquals("e3", field(result, 2));
        }

        @Test
        @DisplayName("Debe serializar 'd3' cuando el en passant está disponible en d3")
        void should_serialize_en_passant_d3() {
            String result = serializer.serialize(status("w KQkq d3 0 2"));

            assertEquals("d3", field(result, 2));
        }

        @ParameterizedTest(name = "En passant en ''{0}''")
        @CsvSource({
                "a3", "b3", "c3", "d3", "e3", "f3", "g3", "h3",
                "a6", "b6", "c6", "d6", "e6", "f6", "g6", "h6"
        })
        @DisplayName("Debe serializar correctamente cualquier casilla de en passant válida")
        void should_serialize_any_valid_en_passant_square(String square) {
            String turnColor = square.endsWith("6") ? "b" : "w";
            String result = serializer.serialize(status(turnColor + " - " + square + " 0 2"));

            assertEquals(square, field(result, 2));
        }
    }

    // =========================================================================
    // Campo 3 — Halfmove clock
    // =========================================================================

    @Nested
    @DisplayName("Reloj de medios movimientos — halfmoveClock (campo 3)")
    class HalfmoveClockField {

        @Test
        @DisplayName("Debe serializar halfmoveClock 0 como '0'")
        void should_serialize_zero_halfmove_clock() {
            String result = serializer.serialize(status("w - - 0 1"));

            assertEquals("0", field(result, 3));
        }

        @Test
        @DisplayName("Debe serializar un halfmoveClock distinto de cero correctamente")
        void should_serialize_nonzero_halfmove_clock() {
            String result = serializer.serialize(status("b - - 7 10"));

            assertEquals("7", field(result, 3));
        }

        @ParameterizedTest(name = "halfmoveClock = {0}")
        @CsvSource({"0", "1", "10", "49", "99"})
        @DisplayName("Debe serializar distintos valores de halfmoveClock correctamente")
        void should_serialize_various_halfmove_clocks(int halfmove) {
            String result = serializer.serialize(status("w - - " + halfmove + " 1"));

            assertEquals(String.valueOf(halfmove), field(result, 3));
        }
    }

    // =========================================================================
    // Campo 4 — Número de turno
    // =========================================================================

    @Nested
    @DisplayName("Número de turno (campo 4)")
    class TurnField {

        @Test
        @DisplayName("Debe serializar el turno 1 como '1'")
        void should_serialize_turn_one() {
            String result = serializer.serialize(status("w KQkq - 0 1"));

            assertEquals("1", field(result, 4));
        }

        @Test
        @DisplayName("Debe serializar correctamente un turno avanzado")
        void should_serialize_advanced_turn() {
            String result = serializer.serialize(status("b - - 0 42"));

            assertEquals("42", field(result, 4));
        }

        @ParameterizedTest(name = "Turno = {0}")
        @CsvSource({"1", "5", "20", "100", "200"})
        @DisplayName("Debe serializar distintos números de turno correctamente")
        void should_serialize_various_turns(int turn) {
            String result = serializer.serialize(status("w - - 0 " + turn));

            assertEquals(String.valueOf(turn), field(result, 4));
        }
    }

    // =========================================================================
    // Round-trip: serialize ∘ deserialize = identidad
    // =========================================================================

    @Nested
    @DisplayName("Round-trip: serialize ∘ deserialize = identidad")
    class RoundTrip {

        @ParameterizedTest(name = "Status FEN: ''{0}''")
        @CsvSource({
                "w KQkq - 0 1",
                "b KQkq e6 0 1",
                "w - - 0 1",
                "b kq - 5 10",
                "w Qk d3 3 15",
                "b - - 10 55",
                "w K - 0 30",
                "b q e3 1 8"
        })
        @DisplayName("serialize(deserialize(fen)) debe devolver el mismo string FEN de status")
        void should_round_trip_status_fen(String expectedFen) {
            GameStatus gameStatus = status(expectedFen);
            String result = serializer.serialize(gameStatus);

            assertEquals(expectedFen, result,
                    "serialize(deserialize(fen)) debe reproducir el mismo FEN de status");
        }
    }
}
