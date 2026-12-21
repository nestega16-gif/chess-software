package software.ulpgc.chess.architecture.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.model.state.CastlingRights;
import software.ulpgc.chess.architecture.model.state.EnPassantRights;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.chess.architecture.fixtures.Moves.move;
import static software.ulpgc.chess.architecture.fixtures.PositionBuilder.position;

@DisplayName("Position")
class PositionTest {

    @Nested
    @DisplayName("after: tablero")
    class BoardAfter {

        @Test
        @DisplayName("mueve la pieza de origen a destino")
        void moves_piece() {
            Position after = Position.initialPosition().after(move("g1", "f3"));

            assertEquals(Piece.from("N"), after.pieceAt(Square.from("f3")));
            assertNull(after.pieceAt(Square.from("g1")));
        }

        @Test
        @DisplayName("no modifica la posición original")
        void does_not_modify_original() {
            Position initial = Position.initialPosition();

            initial.after(move("e2", "e4"));

            assertEquals(Position.initialPosition(), initial);
        }
    }

    @Nested
    @DisplayName("after: turno y relojes")
    class TurnAndClocks {

        @Test
        @DisplayName("cambia el color activo")
        void switches_active_color() {
            Position afterWhite = Position.initialPosition().after(move("e2", "e4"));
            Position afterBlack = afterWhite.after(move("e7", "e5"));

            assertEquals(Color.Black, afterWhite.state().activeColor());
            assertEquals(Color.White, afterBlack.state().activeColor());
        }

        @Test
        @DisplayName("el número de jugada solo sube tras mover las negras")
        void fullmove_number_increases_after_black() {
            Position afterWhite = Position.initialPosition().after(move("e2", "e4"));
            Position afterBlack = afterWhite.after(move("e7", "e5"));

            assertEquals(1, afterWhite.state().fullmoveNumber());
            assertEquals(2, afterBlack.state().fullmoveNumber());
        }

        @Test
        @DisplayName("el reloj de medios movimientos sube con un movimiento normal")
        void halfmove_clock_increases() {
            Position position = position().with("e1", "K").with("e8", "k").with("a1", "R").clocks(5, 10).build();

            assertEquals(6, position.after(move("a1", "a4")).state().halfmoveClock());
        }

        @Test
        @DisplayName("el reloj de medios movimientos vuelve a 0 al mover un peón")
        void halfmove_clock_resets_on_pawn_move() {
            Position position = position().with("e1", "K").with("e8", "k").with("a2", "P").clocks(5, 10).build();

            assertEquals(0, position.after(move("a2", "a3")).state().halfmoveClock());
        }

        @Test
        @DisplayName("el reloj de medios movimientos vuelve a 0 al capturar")
        void halfmove_clock_resets_on_capture() {
            Position position = position().with("e1", "K").with("e8", "k").with("a1", "R").with("a7", "n").clocks(5, 10).build();

            assertEquals(0, position.after(move("a1", "a7")).state().halfmoveClock());
        }
    }

    @Nested
    @DisplayName("after: derechos de captura al paso")
    class EnPassantAfter {

        @Test
        @DisplayName("un avance doble de peón blanco crea el derecho en la casilla saltada")
        void white_double_step_creates_right() {
            Position after = Position.initialPosition().after(move("e2", "e4"));

            assertEquals(Optional.of(new EnPassantRights(Square.from("e3"))), after.state().enPassantRights());
        }

        @Test
        @DisplayName("un avance doble de peón negro crea el derecho en la casilla saltada")
        void black_double_step_creates_right() {
            Position after = Position.initialPosition().after(move("e2", "e4")).after(move("d7", "d5"));

            assertEquals(Optional.of(new EnPassantRights(Square.from("d6"))), after.state().enPassantRights());
        }

        @Test
        @DisplayName("cualquier otro movimiento borra el derecho")
        void other_move_clears_right() {
            Position after = Position.initialPosition().after(move("e2", "e4")).after(move("g8", "f6"));

            assertFalse(after.state().hasEnPassantRights());
        }

        @Test
        @DisplayName("un avance simple de peón no crea derecho")
        void single_step_creates_no_right() {
            assertFalse(Position.initialPosition().after(move("e2", "e3")).state().hasEnPassantRights());
        }
    }

    @Nested
    @DisplayName("after: derechos de enroque")
    class CastlingAfter {

        private final Position position = position()
                .with("e1", "K").with("a1", "R").with("h1", "R")
                .with("e8", "k").with("a8", "r").with("h8", "r")
                .castling("KQkq").build();

        @Test
        @DisplayName("mover el rey quita los dos derechos de su color")
        void king_move_removes_both_rights() {
            assertEquals(Optional.of(CastlingRights.from("kq")), position.after(move("e1", "e2")).state().castlingRights());
        }

        @Test
        @DisplayName("mover una torre quita el derecho de su lado")
        void rook_move_removes_its_side() {
            assertEquals(Optional.of(CastlingRights.from("Qkq")), position.after(move("h1", "h4")).state().castlingRights());
        }

        @Test
        @DisplayName("capturar una torre en su casilla inicial quita el derecho del rival")
        void capturing_rook_removes_opponent_right() {
            assertEquals(Optional.of(CastlingRights.from("Qq")), position.after(move("h1", "h8")).state().castlingRights());
        }

        @Test
        @DisplayName("un movimiento que no toca reyes ni torres conserva los derechos")
        void unrelated_move_keeps_rights() {
            Position after = Position.initialPosition().after(move("e2", "e4"));

            assertEquals(Optional.of(CastlingRights.from("KQkq")), after.state().castlingRights());
        }
    }

    @Nested
    @DisplayName("Consultas")
    class Queries {

        @Test
        @DisplayName("pieceAt delega en el tablero")
        void piece_at() {
            assertEquals(Piece.from("Q"), Position.initialPosition().pieceAt(Square.from("d1")));
        }

        @Test
        @DisplayName("isPathClear delega en el tablero")
        void path_clear() {
            assertFalse(Position.initialPosition().isPathClear(move("a1", "a3")));
            assertTrue(Position.initialPosition().isPathClear(move("a2", "a4")));
        }

        @Test
        @DisplayName("hasEnPassantRights refleja el estado")
        void en_passant_rights() {
            assertTrue(position().with("e1", "K").with("e8", "k").enPassant("e3").build().hasEnPassantRights());
            assertFalse(Position.initialPosition().hasEnPassantRights());
        }
    }
}
