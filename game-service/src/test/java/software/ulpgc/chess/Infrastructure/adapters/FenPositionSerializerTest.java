package software.ulpgc.chess.Infrastructure.adapters;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Color;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.State;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.ulpgc.chess.architecture.fixtures.Moves.move;

@DisplayName("FenPositionSerializer")
class FenPositionSerializerTest {

    private final FenPositionSerializer serializer = new FenPositionSerializer();

    @Test
    @DisplayName("serializa la posición inicial")
    void initial_position() {
        assertEquals("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1",
                serializer.serialize(Game.initialGame().position()));
    }

    @Test
    @DisplayName("tras e4 marca la casilla de captura al paso y el turno de negras")
    void after_double_step() {
        assertEquals("rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1",
                serializer.serialize(Game.initialGame().position().after(move("e2", "e4"))));
    }

    @Test
    @DisplayName("sin derechos de enroque escribe un guion y respeta los relojes")
    void without_castling_rights() {
        assertEquals("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w - - 3 10",
                serializer.serialize(new Position(Game.initialGame().position().board(),
                        new State(Color.White, Optional.empty(), Optional.empty(), 3, 10))));
    }
}
