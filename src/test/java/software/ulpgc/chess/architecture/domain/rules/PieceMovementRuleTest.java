package software.ulpgc.chess.architecture.domain.rules;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import software.ulpgc.chess.architecture.model.Position;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.chess.architecture.fixtures.Moves.move;
import static software.ulpgc.chess.architecture.fixtures.PositionBuilder.position;

@DisplayName("PieceMovementRule")
class PieceMovementRuleTest {

    private static boolean isValid(Position position, String from, String to) {
        return new PieceMovementRule(position).isValid(move(from, to));
    }

    @ParameterizedTest(name = "''{0}'' en {1}: {1} -> {2} = {3}")
    @CsvSource({
            "R, d4, d8, true", "R, d4, g7, false",
            "B, d4, g7, true", "B, d4, d8, false",
            "Q, d4, d8, true", "Q, d4, g7, true", "Q, d4, e6, false",
            "N, d4, e6, true", "N, d4, d6, false",
            "K, d4, d5, true", "K, d4, d6, false",
            "P, d4, d5, true", "P, d4, d6, false"
    })
    @DisplayName("aplica la regla de movimiento de cada tipo de pieza")
    void delegates_by_piece_type(String symbol, String from, String to, boolean expected) {
        Position position = position().with("a1", "K").with("h8", "k").with(from, symbol).build();

        assertEquals(expected, isValid(position, from, to));
    }

    @Test
    @DisplayName("el enroque es un movimiento válido del rey")
    void castling() {
        Position position = position().with("e1", "K").with("h1", "R").with("e8", "k").castling("K").build();

        assertTrue(isValid(position, "e1", "g1"));
    }

    @Test
    @DisplayName("la captura al paso es un movimiento válido del peón")
    void en_passant() {
        Position position = position().with("e1", "K").with("e8", "k").with("e5", "P").with("d5", "p").enPassant("d6").build();

        assertTrue(isValid(position, "e5", "d6"));
    }
}
