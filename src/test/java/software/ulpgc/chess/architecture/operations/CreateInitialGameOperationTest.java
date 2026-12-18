package software.ulpgc.chess.architecture.operations;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Game;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CreateInitialGameOperation")
class CreateInitialGameOperationTest {

    private final Game game = new CreateInitialGameOperation().execute(null);

    @Test
    @DisplayName("crea una partida en la posición inicial")
    void creates_initial_game() {
        assertEquals(Game.initialGame(), game);
    }

    @Test
    @DisplayName("la partida creada no tiene movimientos")
    void has_no_moves() {
        assertTrue(game.moves().isEmpty());
    }
}
