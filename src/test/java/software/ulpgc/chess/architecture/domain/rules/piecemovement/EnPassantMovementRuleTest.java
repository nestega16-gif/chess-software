package software.ulpgc.chess.architecture.domain.rules.piecemovement;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Position;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.chess.architecture.fixtures.Moves.move;
import static software.ulpgc.chess.architecture.fixtures.PositionBuilder.position;

@DisplayName("EnPassantMovementRule")
class EnPassantMovementRuleTest {

    private static boolean isValid(Position position, String from, String to) {
        return new EnPassantMovementRule(position).isValid(move(from, to));
    }

    @Test
    @DisplayName("un peón blanco captura al paso en la casilla del derecho")
    void white_captures() {
        Position position = position().with("e5", "P").with("d5", "p").enPassant("d6").build();

        assertTrue(isValid(position, "e5", "d6"));
    }

    @Test
    @DisplayName("un peón negro captura al paso en la casilla del derecho")
    void black_captures() {
        Position position = position().with("d4", "p").with("e4", "P").enPassant("e3").blackToMove().build();

        assertTrue(isValid(position, "d4", "e3"));
    }

    @Test
    @DisplayName("sin derecho de captura al paso no es válido")
    void no_right() {
        Position position = position().with("e5", "P").with("d5", "p").build();

        assertFalse(isValid(position, "e5", "d6"));
    }

    @Test
    @DisplayName("a una casilla distinta de la del derecho no es válido")
    void wrong_target() {
        Position position = position().with("e5", "P").with("d5", "p").with("f5", "p").enPassant("d6").build();

        assertFalse(isValid(position, "e5", "f6"));
    }

    @Test
    @DisplayName("un peón blanco no captura al paso hacia atrás")
    void wrong_direction() {
        Position position = position().with("e5", "P").enPassant("d4").build();

        assertFalse(isValid(position, "e5", "d4"));
    }
}
