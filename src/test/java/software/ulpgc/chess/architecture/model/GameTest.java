package software.ulpgc.chess.architecture.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Game")
class GameTest {

    private final Game game = Game.initialGame();

    @Test
    @DisplayName("una partida nueva no tiene movimientos")
    void initial_game_has_no_moves() {
        assertNotNull(game.moves());
        assertTrue(game.moves().isEmpty());
    }

    @Test
    @DisplayName("una partida nueva parte del tablero inicial")
    void initial_game_has_initial_board() {
        assertEquals(Board.initialBoard(), game.position().board());
    }

    @Test
    @DisplayName("una partida nueva parte del estado inicial")
    void initial_game_has_initial_state() {
        assertEquals(State.initialState(), game.position().gameStatus());
    }
}
