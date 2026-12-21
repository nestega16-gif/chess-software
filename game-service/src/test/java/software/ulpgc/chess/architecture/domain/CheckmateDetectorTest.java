package software.ulpgc.chess.architecture.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.PlayedMove;
import software.ulpgc.chess.architecture.model.Position;

import java.util.Optional;

import static software.ulpgc.chess.architecture.fixtures.Moves.move;
import static software.ulpgc.chess.architecture.fixtures.PositionBuilder.position;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CheckmateDetector")
class CheckmateDetectorTest {

    private final Position foolsMate = playAll("f2", "f3", "e7", "e5", "g2", "g4", "d8", "h4");
    private final Position backRankMate = position()
            .with("g1", "K").with("f2", "P").with("g2", "P").with("h2", "P").with("a1", "r").with("a8", "k").build();
    private final Position stalemate = position()
            .with("h8", "k").with("g6", "Q").with("f7", "K").blackToMove().build();

    private static Position playAll(String... squares) {
        Game game = Game.initialGame();
        for (int i = 0; i < squares.length; i += 2)
            game = new MoveExecutor(game).execute(new PlayedMove(move(squares[i], squares[i + 1]), Optional.empty()));
        return game.position();
    }

    @Nested
    @DisplayName("isCheckmate")
    class IsCheckmate {

        @Test
        @DisplayName("el mate del loco es mate")
        void fools_mate() {
            assertTrue(new CheckmateDetector(foolsMate).isCheckmate());
        }

        @Test
        @DisplayName("el mate del pasillo es mate")
        void back_rank_mate() {
            assertTrue(new CheckmateDetector(backRankMate).isCheckmate());
        }

        @Test
        @DisplayName("no es mate si otra pieza puede tapar el jaque")
        void blockable_check() {
            Position blockable = position()
                    .with("g1", "K").with("f2", "P").with("g2", "P").with("h2", "P").with("e3", "B").with("a1", "r").with("a8", "k").build();

            assertFalse(new CheckmateDetector(blockable).isCheckmate());
        }

        @Test
        @DisplayName("no es mate si el rey puede escapar")
        void escapable_check() {
            Position escapable = position()
                    .with("g1", "K").with("f2", "P").with("g2", "P").with("a1", "r").with("a8", "k").build();

            assertFalse(new CheckmateDetector(escapable).isCheckmate());
        }

        @Test
        @DisplayName("el ahogado no es mate")
        void stalemate_is_not_checkmate() {
            assertFalse(new CheckmateDetector(stalemate).isCheckmate());
        }

        @Test
        @DisplayName("la posición inicial no es mate")
        void initial_position() {
            assertFalse(new CheckmateDetector(Game.initialGame().position()).isCheckmate());
        }
    }

    @Nested
    @DisplayName("isStalemate")
    class IsStalemate {

        @Test
        @DisplayName("sin jaque y sin jugadas legales es ahogado")
        void stalemate() {
            assertTrue(new CheckmateDetector(stalemate).isStalemate());
        }

        @Test
        @DisplayName("el mate no es ahogado")
        void checkmate_is_not_stalemate() {
            assertFalse(new CheckmateDetector(backRankMate).isStalemate());
        }

        @Test
        @DisplayName("la posición inicial no es ahogado")
        void initial_position() {
            assertFalse(new CheckmateDetector(Game.initialGame().position()).isStalemate());
        }
    }
}
