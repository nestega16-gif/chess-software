package software.ulpgc.chess.architecture.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.List;
import java.util.Optional;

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
        assertEquals(State.initialState(), game.position().state());
    }

    private static PlayedMove played(String from, String to) {
        return new PlayedMove(new Move(Square.from(from), Square.from(to)), Optional.empty());
    }

    @Nested
    @DisplayName("with")
    class With {

        private final PlayedMove move = played("e2", "e4");
        private final Position next = Position.initialPosition().after(move.move());

        @Test
        @DisplayName("añade el movimiento al historial")
        void appends_move() {
            Game result = game.with(move, next);

            assertEquals(List.of(move), result.moves());
        }

        @Test
        @DisplayName("sustituye la posición por la nueva")
        void replaces_position() {
            assertEquals(next, game.with(move, next).position());
        }

        @Test
        @DisplayName("mantiene el orden de los movimientos anteriores")
        void keeps_previous_moves_in_order() {
            PlayedMove reply = played("e7", "e5");

            Game result = game.with(move, next).with(reply, next.after(reply.move()));

            assertEquals(List.of(move, reply), result.moves());
        }

        @Test
        @DisplayName("no modifica la partida original")
        void does_not_modify_original() {
            game.with(move, next);

            assertTrue(game.moves().isEmpty());
            assertEquals(Position.initialPosition(), game.position());
        }
    }
}
