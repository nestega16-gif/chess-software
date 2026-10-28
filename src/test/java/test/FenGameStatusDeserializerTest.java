package test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import software.ulpgc.chess.Infraestructure.adapters.FenGameStatusDeserializer;
import software.ulpgc.chess.architecture.domain.game.CastlingRights;
import software.ulpgc.chess.architecture.domain.game.CastlingRightsType;
import software.ulpgc.chess.architecture.domain.game.EnPassantStatus;
import software.ulpgc.chess.architecture.domain.game.GameStatus;
import software.ulpgc.chess.architecture.domain.model.Color;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Tests para FenGameStatusDeserializer")
public class FenGameStatusDeserializerTest {

    private FenGameStatusDeserializer deserializer;

    @BeforeEach
    void setUp() {
        deserializer = new FenGameStatusDeserializer();
    }

    @Nested
    @DisplayName("Color activo")
    class ActiveColor {

        @Test
        @DisplayName("Debe deserializar 'w' como Color.White")
        void should_deserialize_white_active_color() {
            GameStatus status = deserializer.deserialize("w KQkq - 0 1");

            assertNotNull(status);
            assertEquals(Color.White, status.activeColor());
        }

        @Test
        @DisplayName("Debe deserializar 'b' como Color.Black")
        void should_deserialize_black_active_color() {
            GameStatus status = deserializer.deserialize("b KQkq - 0 1");

            assertNotNull(status);
            assertEquals(Color.Black, status.activeColor());
        }

        @ParameterizedTest(name = "Símbolo ''{0}'' debe mapear a Color.{1}")
        @CsvSource({
                "w, White",
                "b, Black"
        })
        @DisplayName("Debe mapear correctamente los símbolos de color")
        void should_map_color_symbols(char symbol, String expectedColorName) {
            GameStatus status = deserializer.deserialize(symbol + " KQkq - 0 1");

            assertNotNull(status);
            assertEquals(Color.valueOf(expectedColorName), status.activeColor());
        }
    }

    @Nested
    @DisplayName("Derechos de enroque (CastlingRights)")
    class CastlingRightsTests {

        @Test
        @DisplayName("Debe deserializar 'KQkq' con los cuatro derechos de enroque disponibles")
        void should_deserialize_all_castling_rights() {
            GameStatus status = deserializer.deserialize("w KQkq - 0 1");

            assertNotNull(status);
            CastlingRights rights = status.castlingRights();
            assertNotNull(rights);
            assertEquals(4, rights.castlingRightsTypes().size());
            assertTrue(rights.castlingRightsTypes().contains(CastlingRightsType.WhiteKingSide));
            assertTrue(rights.castlingRightsTypes().contains(CastlingRightsType.WhiteQueenSide));
            assertTrue(rights.castlingRightsTypes().contains(CastlingRightsType.BlackKingSide));
            assertTrue(rights.castlingRightsTypes().contains(CastlingRightsType.BlackQueenSide));
        }

        @Test
        @DisplayName("Debe deserializar '-' como ningún derecho de enroque")
        void should_deserialize_no_castling_rights() {
            GameStatus status = deserializer.deserialize("w - - 0 1");

            assertNotNull(status);
            CastlingRights rights = status.castlingRights();
            assertNotNull(rights);
            assertTrue(rights.castlingRightsTypes().isEmpty());
        }

        @Test
        @DisplayName("Debe deserializar 'KQ' con solo los derechos de enroque blancos")
        void should_deserialize_white_only_castling_rights() {
            GameStatus status = deserializer.deserialize("w KQ - 0 1");

            assertNotNull(status);
            CastlingRights rights = status.castlingRights();
            assertEquals(2, rights.castlingRightsTypes().size());
            assertTrue(rights.castlingRightsTypes().contains(CastlingRightsType.WhiteKingSide));
            assertTrue(rights.castlingRightsTypes().contains(CastlingRightsType.WhiteQueenSide));
            assertFalse(rights.castlingRightsTypes().contains(CastlingRightsType.BlackKingSide));
            assertFalse(rights.castlingRightsTypes().contains(CastlingRightsType.BlackQueenSide));
        }

        @Test
        @DisplayName("Debe deserializar 'kq' con solo los derechos de enroque negros")
        void should_deserialize_black_only_castling_rights() {
            GameStatus status = deserializer.deserialize("b kq - 0 1");

            assertNotNull(status);
            CastlingRights rights = status.castlingRights();
            assertEquals(2, rights.castlingRightsTypes().size());
            assertFalse(rights.castlingRightsTypes().contains(CastlingRightsType.WhiteKingSide));
            assertFalse(rights.castlingRightsTypes().contains(CastlingRightsType.WhiteQueenSide));
            assertTrue(rights.castlingRightsTypes().contains(CastlingRightsType.BlackKingSide));
            assertTrue(rights.castlingRightsTypes().contains(CastlingRightsType.BlackQueenSide));
        }

        @Test
        @DisplayName("Debe deserializar 'K' con solo el enroque corto blanco")
        void should_deserialize_white_kingside_only() {
            GameStatus status = deserializer.deserialize("w K - 0 1");

            assertNotNull(status);
            CastlingRights rights = status.castlingRights();
            assertEquals(1, rights.castlingRightsTypes().size());
            assertTrue(rights.castlingRightsTypes().contains(CastlingRightsType.WhiteKingSide));
        }

        @Test
        @DisplayName("Debe deserializar 'q' con solo el enroque largo negro")
        void should_deserialize_black_queenside_only() {
            GameStatus status = deserializer.deserialize("b q - 0 1");

            assertNotNull(status);
            CastlingRights rights = status.castlingRights();
            assertEquals(1, rights.castlingRightsTypes().size());
            assertTrue(rights.castlingRightsTypes().contains(CastlingRightsType.BlackQueenSide));
        }
    }

    @Nested
    @DisplayName("Derechos de captura al paso (EnPassantRights)")
    class EnPassantRightsTests {

        @Test
        @DisplayName("Debe deserializar '-' como en passant no disponible")
        void should_deserialize_no_en_passant() {
            GameStatus status = deserializer.deserialize("w KQkq - 0 1");

            assertNotNull(status);
            assertNotNull(status.enPassantRights());
            assertEquals(EnPassantStatus.NotAvailable, status.enPassantRights().status());
            assertFalse(status.enPassantRights().passantIsAvailable());
            assertNull(status.enPassantRights().square());
        }

        @Test
        @DisplayName("Debe deserializar 'e6' como en passant disponible en e6")
        void should_deserialize_en_passant_e6() {
            GameStatus status = deserializer.deserialize("b KQkq e6 0 6");

            assertNotNull(status);
            assertNotNull(status.enPassantRights());
            assertEquals(EnPassantStatus.Available, status.enPassantRights().status());
            assertTrue(status.enPassantRights().passantIsAvailable());
            assertNotNull(status.enPassantRights().square());
        }

        @Test
        @DisplayName("Debe deserializar 'e3' como en passant disponible en e3")
        void should_deserialize_en_passant_e3() {
            GameStatus status = deserializer.deserialize("w KQkq e3 0 2");

            assertNotNull(status);
            assertTrue(status.enPassantRights().passantIsAvailable());
            assertNotNull(status.enPassantRights().square());
        }

        @Test
        @DisplayName("Debe deserializar 'd3' como en passant disponible en d3")
        void should_deserialize_en_passant_d3() {
            GameStatus status = deserializer.deserialize("w KQkq d3 0 2");

            assertNotNull(status);
            assertTrue(status.enPassantRights().passantIsAvailable());
        }
    }

    @Nested
    @DisplayName("Reloj de medios movimientos (halfmoveClock)")
    class HalfmoveClock {

        @Test
        @DisplayName("Debe deserializar halfmoveClock 0 en la posición inicial")
        void should_deserialize_zero_halfmove_clock() {
            GameStatus status = deserializer.deserialize("w KQkq - 0 1");

            assertNotNull(status);
            assertEquals(0, status.halfmoveClock());
        }

        @Test
        @DisplayName("Debe deserializar un halfmoveClock distinto de cero")
        void should_deserialize_nonzero_halfmove_clock() {
            GameStatus status = deserializer.deserialize("b - - 5 10");

            assertNotNull(status);
            assertEquals(5, status.halfmoveClock());
        }

        @ParameterizedTest(name = "halfmoveClock = {0}")
        @CsvSource({"0", "1", "10", "49", "99"})
        @DisplayName("Debe deserializar correctamente distintos valores de halfmoveClock")
        void should_deserialize_various_halfmove_clocks(int halfmove) {
            GameStatus status = deserializer.deserialize("w - - " + halfmove + " 1");

            assertNotNull(status);
            assertEquals(halfmove, status.halfmoveClock());
        }
    }

    @Nested
    @DisplayName("Número de turno (turn)")
    class TurnNumber {

        @Test
        @DisplayName("Debe deserializar el turno 1 en la posición inicial")
        void should_deserialize_turn_one() {
            GameStatus status = deserializer.deserialize("w KQkq - 0 1");

            assertNotNull(status);
            assertEquals(1, status.turn());
        }

        @Test
        @DisplayName("Debe deserializar correctamente un turno avanzado")
        void should_deserialize_advanced_turn() {
            GameStatus status = deserializer.deserialize("b - - 0 42");

            assertNotNull(status);
            assertEquals(42, status.turn());
        }

        @ParameterizedTest(name = "Turno = {0}")
        @CsvSource({"1", "5", "20", "100", "200"})
        @DisplayName("Debe deserializar correctamente distintos números de turno")
        void should_deserialize_various_turns(int turn) {
            GameStatus status = deserializer.deserialize("w KQkq - 0 " + turn);

            assertNotNull(status);
            assertEquals(turn, status.turn());
        }
    }

    @Nested
    @DisplayName("Posiciones FEN completas")
    class CompleteFenPositions {

        @Test
        @DisplayName("Debe deserializar correctamente el status de la posición inicial")
        void should_deserialize_initial_position_status() {
            GameStatus status = deserializer.deserialize("w KQkq - 0 1");

            assertNotNull(status);
            assertEquals(Color.White, status.activeColor());
            assertFalse(status.enPassantRights().passantIsAvailable());
            assertEquals(0, status.halfmoveClock());
            assertEquals(1, status.turn());
            assertEquals(4, status.castlingRights().castlingRightsTypes().size());
        }

        @Test
        @DisplayName("Debe deserializar correctamente el status tras 1. e4 (turno negro, en passant en e6)")
        void should_deserialize_status_after_e4() {
            GameStatus status = deserializer.deserialize("b KQkq e6 0 1");

            assertNotNull(status);
            assertEquals(Color.Black, status.activeColor());
            assertTrue(status.enPassantRights().passantIsAvailable());
            assertEquals(0, status.halfmoveClock());
            assertEquals(1, status.turn());
        }

        @Test
        @DisplayName("Debe deserializar correctamente un status de fin de juego sin enroques ni en passant")
        void should_deserialize_endgame_status() {
            GameStatus status = deserializer.deserialize("w - - 10 55");

            assertNotNull(status);
            assertEquals(Color.White, status.activeColor());
            assertTrue(status.castlingRights().castlingRightsTypes().isEmpty());
            assertFalse(status.enPassantRights().passantIsAvailable());
            assertEquals(10, status.halfmoveClock());
            assertEquals(55, status.turn());
        }

        @Test
        @DisplayName("Debe deserializar correctamente un status con enroques parciales y en passant activo")
        void should_deserialize_midgame_status_with_partial_castling_and_en_passant() {
            // Negro, solo enroque corto negro y largo blanco, en passant en d3, 3 medios movimientos, turno 15
            GameStatus status = deserializer.deserialize("b Qk d3 3 15");

            assertNotNull(status);
            assertEquals(Color.Black, status.activeColor());
            assertEquals(2, status.castlingRights().castlingRightsTypes().size());
            assertTrue(status.castlingRights().castlingRightsTypes().contains(CastlingRightsType.WhiteQueenSide));
            assertTrue(status.castlingRights().castlingRightsTypes().contains(CastlingRightsType.BlackKingSide));
            assertTrue(status.enPassantRights().passantIsAvailable());
            assertEquals(3, status.halfmoveClock());
            assertEquals(15, status.turn());
        }
    }
}
