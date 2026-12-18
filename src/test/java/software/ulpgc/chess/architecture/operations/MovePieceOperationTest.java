package software.ulpgc.chess.architecture.operations;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Color;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.PromotionPiece;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.chess.architecture.fixtures.Moves.move;
import static software.ulpgc.chess.architecture.fixtures.PositionBuilder.position;

@DisplayName("MovePieceOperation")
class MovePieceOperationTest {

    private record Input(Move nextMove, Game game, Optional<PromotionPiece> promotionPiece) implements MovePieceOperation.Input {
    }

    private final MovePieceOperation operation = new MovePieceOperation();

    private Optional<Game> play(Game game, String from, String to) {
        return operation.execute(new Input(move(from, to), game, Optional.empty()));
    }

    private Optional<Game> play(Game game, String from, String to, PromotionPiece promotionPiece) {
        return operation.execute(new Input(move(from, to), game, Optional.of(promotionPiece)));
    }

    /** Juega una secuencia de movimientos válidos desde la posición inicial. */
    private Game playAll(String... squares) {
        Game game = Game.initialGame();
        for (int i = 0; i < squares.length; i += 2)
            game = play(game, squares[i], squares[i + 1]).orElseThrow();
        return game;
    }

    private static Piece pieceAt(Game game, String square) {
        return game.position().pieceAt(Square.from(square));
    }

    @Nested
    @DisplayName("Movimiento válido")
    class ValidMove {

        private final Game game = playAll("e2", "e4");

        @Test
        @DisplayName("mueve la pieza")
        void moves_piece() {
            assertEquals(Piece.from("P"), pieceAt(game, "e4"));
            assertNull(pieceAt(game, "e2"));
        }

        @Test
        @DisplayName("añade el movimiento al historial")
        void records_move() {
            assertEquals(List.of(move("e2", "e4")), game.moves());
        }

        @Test
        @DisplayName("pasa el turno al rival")
        void switches_turn() {
            assertEquals(Color.Black, game.position().state().activeColor());
        }

        @Test
        @DisplayName("no modifica la partida original")
        void does_not_modify_original() {
            Game initial = Game.initialGame();

            play(initial, "e2", "e4");

            assertEquals(Game.initialGame(), initial);
        }
    }

    @Nested
    @DisplayName("Movimiento inválido")
    class InvalidMove {

        @Test
        @DisplayName("devuelve Optional.empty()")
        void returns_empty() {
            assertEquals(Optional.empty(), play(Game.initialGame(), "e2", "e5"));
        }

        @Test
        @DisplayName("rechaza mover una pieza del rival")
        void opponent_piece() {
            assertEquals(Optional.empty(), play(Game.initialGame(), "e7", "e5"));
        }
    }

    @Nested
    @DisplayName("Jugadas especiales")
    class SpecialMoves {

        @Test
        @DisplayName("el enroque corto mueve también la torre")
        void king_side_castling() {
            Game game = playAll("e2", "e4", "e7", "e5", "g1", "f3", "b8", "c6", "f1", "c4", "g8", "f6", "e1", "g1");

            assertEquals(Piece.from("K"), pieceAt(game, "g1"));
            assertEquals(Piece.from("R"), pieceAt(game, "f1"));
            assertNull(pieceAt(game, "e1"));
            assertNull(pieceAt(game, "h1"));
        }

        @Test
        @DisplayName("el enroque largo mueve también la torre")
        void queen_side_castling() {
            Game game = new Game(List.of(), position()
                    .with("e1", "K").with("a1", "R").with("e8", "k").castling("Q").build());

            Game result = play(game, "e1", "c1").orElseThrow();

            assertEquals(Piece.from("K"), pieceAt(result, "c1"));
            assertEquals(Piece.from("R"), pieceAt(result, "d1"));
            assertNull(pieceAt(result, "a1"));
        }

        @Test
        @DisplayName("la captura al paso retira el peón capturado")
        void en_passant() {
            Game game = playAll("e2", "e4", "a7", "a6", "e4", "e5", "d7", "d5", "e5", "d6");

            assertEquals(Piece.from("P"), pieceAt(game, "d6"));
            assertNull(pieceAt(game, "d5"));
            assertNull(pieceAt(game, "e5"));
        }

        @Test
        @DisplayName("la captura al paso solo vale justo después del avance doble")
        void en_passant_expires() {
            Game game = playAll("e2", "e4", "a7", "a6", "e4", "e5", "d7", "d5", "h2", "h3", "h7", "h6");

            assertEquals(Optional.empty(), play(game, "e5", "d6"));
        }
    }

    @Nested
    @DisplayName("Promoción")
    class Promotion {

        private final Game whiteToPromote = new Game(List.of(), position()
                .with("a7", "P").with("b8", "r").with("e1", "K").with("h8", "k").build());

        @Test
        @DisplayName("el peón blanco que llega a la octava fila se convierte en la pieza elegida")
        void white_promotion() {
            Game result = play(whiteToPromote, "a7", "a8", PromotionPiece.Queen).orElseThrow();

            assertEquals(Piece.from("Q"), pieceAt(result, "a8"));
            assertNull(pieceAt(result, "a7"));
        }

        @Test
        @DisplayName("se puede promocionar capturando y a una pieza menor")
        void capture_promotion() {
            Game result = play(whiteToPromote, "a7", "b8", PromotionPiece.Knight).orElseThrow();

            assertEquals(Piece.from("N"), pieceAt(result, "b8"));
        }

        @Test
        @DisplayName("el peón negro promociona en la primera fila con su color")
        void black_promotion() {
            Game game = new Game(List.of(), position()
                    .with("h2", "p").with("e1", "K").with("e8", "k").blackToMove().build());

            Game result = play(game, "h2", "h1", PromotionPiece.Rook).orElseThrow();

            assertEquals(Piece.from("r"), pieceAt(result, "h1"));
        }

        @Test
        @DisplayName("pasa el turno al rival")
        void switches_turn() {
            Game result = play(whiteToPromote, "a7", "a8", PromotionPiece.Queen).orElseThrow();

            assertEquals(Color.Black, result.position().state().activeColor());
        }

        @Test
        @DisplayName("rechaza llegar a la última fila sin elegir pieza")
        void requires_piece() {
            assertEquals(Optional.empty(), play(whiteToPromote, "a7", "a8"));
        }

        @Test
        @DisplayName("ignora la pieza elegida si el movimiento no es una promoción")
        void ignores_piece_without_promotion() {
            Game result = play(Game.initialGame(), "e2", "e4", PromotionPiece.Queen).orElseThrow();

            assertEquals(Piece.from("P"), pieceAt(result, "e4"));
        }
    }
}
