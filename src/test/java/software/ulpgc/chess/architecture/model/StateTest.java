package software.ulpgc.chess.architecture.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.model.state.CastlingRights;
import software.ulpgc.chess.architecture.model.state.EnPassantRights;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("State")
class StateTest {

    @Nested
    @DisplayName("Estado inicial (FEN: w KQkq - 0 1)")
    class InitialState {

        private final State state = State.initialState();

        @Test
        @DisplayName("empiezan las blancas")
        void white_moves_first() {
            assertEquals(Color.White, state.activeColor());
        }

        @Test
        @DisplayName("ambos bandos pueden enrocar por los dos lados")
        void all_castling_rights() {
            assertEquals(Optional.of(CastlingRights.from("KQkq")), state.castlingRights());
            assertTrue(state.hasCastlingRights());
        }

        @Test
        @DisplayName("no hay captura al paso")
        void no_en_passant() {
            assertFalse(state.hasEnPassantRights());
        }

        @Test
        @DisplayName("el reloj de medios movimientos empieza en 0")
        void halfmove_clock_starts_at_zero() {
            assertEquals(0, state.halfmoveClock());
        }

        @Test
        @DisplayName("el número de jugada empieza en 1")
        void fullmove_number_starts_at_one() {
            assertEquals(1, state.fullmoveNumber());
        }
    }

    @Nested
    @DisplayName("Consultas de derechos")
    class Rights {

        @Test
        @DisplayName("sin derechos de enroque, hasCastlingRights es false")
        void without_castling_rights() {
            State state = new State(Color.Black, Optional.empty(), Optional.empty(), 0, 10);

            assertFalse(state.hasCastlingRights());
        }

        @Test
        @DisplayName("con casilla de captura al paso, hasEnPassantRights es true")
        void with_en_passant_rights() {
            State state = new State(Color.Black, Optional.empty(),
                    Optional.of(new EnPassantRights(Square.from("e3"))), 0, 1);

            assertTrue(state.hasEnPassantRights());
        }
    }

    @Nested
    @DisplayName("changeColor")
    class ChangeColor {

        @Test
        @DisplayName("tras las blancas mueven las negras")
        void white_to_black() {
            assertEquals(Color.Black, State.initialState().changeColor());
        }

        @Test
        @DisplayName("tras las negras mueven las blancas")
        void black_to_white() {
            State state = new State(Color.Black, Optional.empty(), Optional.empty(), 0, 1);

            assertEquals(Color.White, state.changeColor());
        }
    }
}
