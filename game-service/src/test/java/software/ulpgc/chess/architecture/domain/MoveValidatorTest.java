package software.ulpgc.chess.architecture.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.PromotionPiece;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.chess.architecture.fixtures.Moves.move;
import static software.ulpgc.chess.architecture.fixtures.PositionBuilder.position;

@DisplayName("MoveValidator")
class MoveValidatorTest {

    private static boolean isValid(Position position, String from, String to) {
        return new MoveValidator(position, Optional.empty()).isValid(move(from, to));
    }

    @Nested
    @DisplayName("Desde la posición inicial")
    class FromInitialPosition {

        private final Position initial = Game.initialGame().position();

        @ParameterizedTest(name = "{0} -> {1}")
        @CsvSource({"e2, e4", "e2, e3", "a2, a4", "g1, f3", "b1, c3"})
        @DisplayName("acepta las aperturas legales")
        void legal_moves(String from, String to) {
            assertTrue(isValid(initial, from, to));
        }

        @ParameterizedTest(name = "{0} -> {1}")
        @CsvSource({
                "e2, e5",
                "e2, e2",
                "e4, e5",
                "e7, e5",
                "a1, a3",
                "c1, e3",
                "d1, d2",
                "g1, g3",
                "e1, e2"
        })
        @DisplayName("rechaza los movimientos ilegales")
        void illegal_moves(String from, String to) {
            assertFalse(isValid(initial, from, to));
        }
    }

    @Test
    @DisplayName("rechaza un movimiento que deja al propio rey en jaque")
    void leaves_king_in_check() {
        Position pinned = position().with("e1", "K").with("e2", "B").with("e8", "r").with("a8", "k").build();

        assertFalse(isValid(pinned, "e2", "d3"));
    }

    @Test
    @DisplayName("acepta el enroque y la captura al paso")
    void special_moves() {
        Position castling = position().with("e1", "K").with("h1", "R").with("e8", "k").castling("K").build();
        Position enPassant = position().with("e1", "K").with("e8", "k").with("e5", "P").with("d5", "p").enPassant("d6").build();

        assertTrue(isValid(castling, "e1", "g1"));
        assertTrue(isValid(enPassant, "e5", "d6"));
    }

    @Test
    @DisplayName("rechaza mover una pieza del rival")
    void opponent_piece() {
        assertFalse(isValid(Game.initialGame().position(), "e7", "e5"));
    }

    @Test
    @DisplayName("la captura al paso solo vale con el derecho de captura al paso")
    void en_passant_requires_rights() {
        Position withoutRights = position().with("e1", "K").with("e8", "k").with("e5", "P").with("d5", "p").build();

        assertFalse(isValid(withoutRights, "e5", "d6"));
    }

    @Nested
    @DisplayName("Promoción")
    class Promotion {

        private final Position whiteToPromote = position().with("a7", "P").with("e1", "K").with("h8", "k").build();

        @Test
        @DisplayName("rechaza llegar a la última fila sin elegir pieza")
        void requires_piece() {
            assertFalse(isValid(whiteToPromote, "a7", "a8"));
        }

        @Test
        @DisplayName("acepta la promoción con pieza elegida")
        void accepts_piece() {
            assertTrue(new MoveValidator(whiteToPromote, Optional.of(PromotionPiece.Queen)).isValid(move("a7", "a8")));
        }
    }
}
