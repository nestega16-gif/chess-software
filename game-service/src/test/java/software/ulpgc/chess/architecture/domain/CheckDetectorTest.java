package software.ulpgc.chess.architecture.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.Color;
import software.ulpgc.chess.architecture.model.Game;

import static software.ulpgc.chess.architecture.fixtures.PositionBuilder.position;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CheckDetector")
class CheckDetectorTest {

    @Test
    @DisplayName("nadie está en jaque en la posición inicial")
    void initial_position() {
        Position position = Game.initialGame().position();

        assertFalse(new CheckDetector(position).isInCheck(Color.White));
        assertFalse(new CheckDetector(position).isInCheck(Color.Black));
    }

    @Test
    @DisplayName("una torre en la misma columna da jaque")
    void rook_check() {
        Position position = position().with("e1", "K").with("e8", "r").with("a8", "k").build();

        assertTrue(new CheckDetector(position).isInCheck(Color.White));
    }

    @Test
    @DisplayName("una pieza en medio tapa el jaque")
    void blocked_check() {
        Position position = position().with("e1", "K").with("e2", "B").with("e8", "r").with("a8", "k").build();

        assertFalse(new CheckDetector(position).isInCheck(Color.White));
    }

    @Test
    @DisplayName("el peón da jaque en diagonal hacia delante, no de frente")
    void pawn_check() {
        Position diagonal = position().with("e1", "K").with("d2", "p").with("a8", "k").build();
        Position front = position().with("e1", "K").with("e2", "p").with("a8", "k").build();

        assertTrue(new CheckDetector(diagonal).isInCheck(Color.White));
        assertFalse(new CheckDetector(front).isInCheck(Color.White));
    }

    @Test
    @DisplayName("el caballo da jaque saltando piezas")
    void knight_check() {
        Position position = position().with("e8", "k").with("d7", "p").with("e7", "p").with("f6", "N").with("a1", "K").build();

        assertTrue(new CheckDetector(position).isInCheck(Color.Black));
    }

    @Test
    @DisplayName("solo mira el color pedido")
    void only_requested_color() {
        Position position = position().with("e1", "K").with("e8", "r").with("a8", "k").build();

        assertFalse(new CheckDetector(position).isInCheck(Color.Black));
    }
}
