package software.ulpgc.chess.architecture.model.state;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.chess.architecture.model.state.CastlingRightsType.*;

@DisplayName("CastlingRights")
class CastlingRightsTest {

    @Test
    @DisplayName("from(\"KQkq\") contiene los cuatro derechos en orden")
    void should_parse_all_rights() {
        assertEquals(List.of(WhiteKingSide, WhiteQueenSide, BlackKingSide, BlackQueenSide),
                CastlingRights.from("KQkq").castlingRightsTypes());
    }

    @Test
    @DisplayName("from con derechos parciales solo contiene esos derechos")
    void should_parse_partial_rights() {
        assertEquals(List.of(WhiteQueenSide, BlackKingSide),
                CastlingRights.from("Qk").castlingRightsTypes());
    }

    @Nested
    @DisplayName("after")
    class After {

        private final CastlingRights all = CastlingRights.from("KQkq");

        private Move move(String from, String to) {
            return new Move(Square.from(from), Square.from(to));
        }

        @ParameterizedTest(name = "{0} -> {1} deja ''{2}''")
        @CsvSource({
                "e1, e2, kq", "e8, e7, KQ",
                "h1, h5, Qkq", "a1, a5, Kkq", "h8, h5, KQq", "a8, a5, KQk",
                "e1, g1, kq", "e8, c8, KQ"
        })
        @DisplayName("mover rey o torre desde su casilla inicial quita los derechos correspondientes")
        void moving_king_or_rook(String from, String to, String remaining) {
            assertEquals(Optional.of(CastlingRights.from(remaining)), all.after(move(from, to)));
        }

        @ParameterizedTest(name = "captura en {1} deja ''{2}''")
        @CsvSource({"b2, h8, KQq", "g2, a8, KQk", "c6, h1, Qkq", "g7, a1, Kkq"})
        @DisplayName("capturar una torre en su casilla inicial quita su derecho")
        void capturing_rook(String from, String to, String remaining) {
            assertEquals(Optional.of(CastlingRights.from(remaining)), all.after(move(from, to)));
        }

        @Test
        @DisplayName("un movimiento que no toca esas casillas conserva todos los derechos")
        void unrelated_move() {
            assertEquals(Optional.of(all), all.after(move("e2", "e4")));
        }

        @Test
        @DisplayName("al perder el último derecho devuelve Optional.empty()")
        void last_right_lost() {
            assertEquals(Optional.empty(), CastlingRights.from("K").after(move("h1", "h2")));
        }
    }
}
