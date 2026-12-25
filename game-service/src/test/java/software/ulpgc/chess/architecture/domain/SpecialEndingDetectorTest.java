package software.ulpgc.chess.architecture.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.fixtures.PositionBuilder;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.PlayedMove;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.chess.architecture.fixtures.Moves.move;
import static software.ulpgc.chess.architecture.fixtures.PositionBuilder.position;

@DisplayName("SpecialEndingDetector")
class SpecialEndingDetectorTest {

    private static final String KNIGHTS_ROUND_TRIP = " g1f3 g8f6 f3g1 f6g8";

    private static SpecialEndingDetector after(String moves) {
        Game game = Game.initialGame();
        for (String m : moves.trim().split(" "))
            game = new MoveExecutor(game).execute(new PlayedMove(move(m.substring(0, 2), m.substring(2, 4)), Optional.empty()));
        return new SpecialEndingDetector(game);
    }

    private static SpecialEndingDetector at(PositionBuilder position) {
        return new SpecialEndingDetector(new Game(List.of(), position.build()));
    }

    private static PositionBuilder kings() {
        return position().with("e1", "K").with("e8", "k");
    }

    @Nested
    @DisplayName("isThreefoldRepetition")
    class IsThreefoldRepetition {

        @Test
        @DisplayName("la posición inicial cuenta como primera aparición")
        void third_occurrence() {
            assertTrue(after(KNIGHTS_ROUND_TRIP.repeat(2)).isThreefoldRepetition());
        }

        @Test
        @DisplayName("dos apariciones no bastan")
        void second_occurrence() {
            assertFalse(after(KNIGHTS_ROUND_TRIP).isThreefoldRepetition());
        }

        @Test
        @DisplayName("una partida recién creada no es repetición")
        void initial_game() {
            assertFalse(new SpecialEndingDetector(Game.initialGame()).isThreefoldRepetition());
        }

        @Test
        @DisplayName("no es la misma posición si se ha perdido el derecho a enrocar")
        void castling_rights_differ() {
            String opening = "e2e4 e7e5";
            String kingsRoundTrip = " e1e2 e8e7 e2e1 e7e8";

            assertFalse(after(opening + kingsRoundTrip.repeat(2)).isThreefoldRepetition());
            assertTrue(after(opening + kingsRoundTrip.repeat(3)).isThreefoldRepetition());
        }

        @Test
        @DisplayName("un paso doble que nadie puede capturar al paso no cambia la posición")
        void unusable_en_passant() {
            assertTrue(after("e2e4" + " g8f6 g1f3 f6g8 f3g1".repeat(2)).isThreefoldRepetition());
        }

        @Test
        @DisplayName("si se podía capturar al paso, la primera aparición es otra posición")
        void usable_en_passant() {
            String opening = "e2e4 a7a6 e4e5 d7d5";

            assertFalse(after(opening + KNIGHTS_ROUND_TRIP.repeat(2)).isThreefoldRepetition());
            assertTrue(after(opening + KNIGHTS_ROUND_TRIP.repeat(3)).isThreefoldRepetition());
        }
    }

    @Nested
    @DisplayName("isFiftyMoveRule")
    class IsFiftyMoveRule {

        @Test
        @DisplayName("se cumple con 100 medias jugadas, 50 de cada bando")
        void hundred_halfmoves() {
            assertTrue(at(kings().clocks(100, 80)).isFiftyMoveRule());
        }

        @Test
        @DisplayName("no se cumple antes de las 100 medias jugadas")
        void fewer_halfmoves() {
            assertFalse(at(kings().clocks(50, 80)).isFiftyMoveRule());
            assertFalse(at(kings().clocks(99, 80)).isFiftyMoveRule());
        }
    }

    @Nested
    @DisplayName("isInsufficientMaterial")
    class IsInsufficientMaterial {

        @Test
        @DisplayName("rey contra rey")
        void lone_kings() {
            assertTrue(at(kings()).isInsufficientMaterial());
        }

        @Test
        @DisplayName("rey y una pieza menor contra rey")
        void one_minor_piece() {
            assertTrue(at(kings().with("c1", "B")).isInsufficientMaterial());
            assertTrue(at(kings().with("b8", "n")).isInsufficientMaterial());
        }

        @Test
        @DisplayName("alfiles de bandos distintos en casillas del mismo color")
        void bishops_on_same_color() {
            assertTrue(at(kings().with("c1", "B").with("f8", "b")).isInsufficientMaterial());
        }

        @Test
        @DisplayName("con alfiles en casillas de distinto color todavía puede haber mate")
        void bishops_on_different_colors() {
            assertFalse(at(kings().with("c1", "B").with("c8", "b")).isInsufficientMaterial());
            assertFalse(at(kings().with("c1", "B").with("f1", "B")).isInsufficientMaterial());
        }

        @Test
        @DisplayName("con dos caballos, o caballo y alfil, todavía puede haber mate")
        void two_minor_pieces() {
            assertFalse(at(kings().with("b1", "N").with("g1", "N")).isInsufficientMaterial());
            assertFalse(at(kings().with("b1", "N").with("c8", "b")).isInsufficientMaterial());
        }

        @Test
        @DisplayName("un peón, una torre o una dama bastan")
        void sufficient_piece() {
            assertFalse(at(kings().with("a2", "P")).isInsufficientMaterial());
            assertFalse(at(kings().with("a1", "R")).isInsufficientMaterial());
            assertFalse(at(kings().with("d8", "q")).isInsufficientMaterial());
        }
    }
}
