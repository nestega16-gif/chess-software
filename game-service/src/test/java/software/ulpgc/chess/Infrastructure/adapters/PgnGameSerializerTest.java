package software.ulpgc.chess.Infrastructure.adapters;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.MoveExecutor;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.PlayedMove;
import software.ulpgc.chess.architecture.model.PromotionPiece;

import java.util.Optional;

import static software.ulpgc.chess.architecture.fixtures.Moves.move;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PgnGameSerializer")
class PgnGameSerializerTest {

    private final PgnGameSerializer serializer = new PgnGameSerializer();

    /** Juega jugadas en coordenadas ("e2e4", "e7e8q") desde la posición inicial. */
    private static Game play(String... moves) {
        Game game = Game.initialGame();
        for (String m : moves)
            game = new MoveExecutor(game).execute(new PlayedMove(move(m.substring(0, 2), m.substring(2, 4)), promotion(m)));
        return game;
    }

    private static Optional<PromotionPiece> promotion(String move) {
        return move.length() == 5 ? Optional.of(PromotionPiece.Queen) : Optional.empty();
    }

    @Test
    @DisplayName("una partida sin jugadas da un texto vacío")
    void empty_game() {
        assertEquals("", serializer.serialize(Game.initialGame()));
    }

    @Test
    @DisplayName("numera las jugadas y escribe peones y piezas")
    void pawns_and_pieces() {
        assertEquals("1.e4 e5 2.Nf3 Nc6", serializer.serialize(play("e2e4", "e7e5", "g1f3", "b8c6")));
    }

    @Test
    @DisplayName("las capturas de peón llevan la columna de origen")
    void pawn_capture() {
        assertEquals("1.e4 d5 2.exd5", serializer.serialize(play("e2e4", "d7d5", "e4d5")));
    }

    @Test
    @DisplayName("la captura al paso es una captura de peón")
    void en_passant() {
        assertEquals("1.e4 a6 2.e5 d5 3.exd6", serializer.serialize(play("e2e4", "a7a6", "e4e5", "d7d5", "e5d6")));
    }

    @Test
    @DisplayName("el enroque corto se escribe O-O")
    void castling() {
        assertEquals("1.e4 e5 2.Nf3 Nc6 3.Bc4 Nf6 4.O-O",
                serializer.serialize(play("e2e4", "e7e5", "g1f3", "b8c6", "f1c4", "g8f6", "e1g1")));
    }

    @Test
    @DisplayName("desambigua por columna cuando dos piezas iguales pueden llegar")
    void disambiguation() {
        assertEquals("1.Nf3 e5 2.d3 e4 3.Nbd2",
                serializer.serialize(play("g1f3", "e7e5", "d2d3", "e5e4", "b1d2")));
    }

    @Test
    @DisplayName("la promoción añade la pieza elegida")
    void promotion() {
        assertEquals("1.h4 g5 2.hxg5 h6 3.gxh6 Nf6 4.h7 Ng8 5.hxg8=Q",
                serializer.serialize(play("h2h4", "g7g5", "h4g5", "h7h6", "g5h6", "g8f6", "h6h7", "f6g8", "h7g8q")));
    }

    @Test
    @DisplayName("marca el jaque con + y el mate con #")
    void check_and_checkmate() {
        assertEquals("1.f3 e5 2.g4 Qh4#", serializer.serialize(play("f2f3", "e7e5", "g2g4", "d8h4")));
    }

    @Test
    @DisplayName("la partida inmortal")
    void immortal_game() {
        Game game = play(
                "e2e4", "e7e5", "f2f4", "e5f4", "f1c4", "d8h4", "e1f1", "b7b5", "c4b5", "g8f6",
                "g1f3", "h4h6", "d2d3", "f6h5", "f3h4", "h6g5", "h4f5", "c7c6", "g2g4", "h5f6",
                "h1g1", "c6b5", "h2h4", "g5g6", "h4h5", "g6g5", "d1f3", "f6g8", "c1f4", "g5f6",
                "b1c3", "f8c5", "c3d5", "f6b2", "f4d6", "c5g1", "e4e5", "b2a1", "f1e2", "b8a6",
                "f5g7", "e8d8", "f3f6", "g8f6", "d6e7");

        assertEquals("1.e4 e5 2.f4 exf4 3.Bc4 Qh4+ 4.Kf1 b5 5.Bxb5 Nf6 6.Nf3 Qh6 7.d3 Nh5 8.Nh4 Qg5 "
                + "9.Nf5 c6 10.g4 Nf6 11.Rg1 cxb5 12.h4 Qg6 13.h5 Qg5 14.Qf3 Ng8 15.Bxf4 Qf6 "
                + "16.Nc3 Bc5 17.Nd5 Qxb2 18.Bd6 Bxg1 19.e5 Qxa1+ 20.Ke2 Na6 21.Nxg7+ Kd8 "
                + "22.Qf6+ Nxf6 23.Be7#", serializer.serialize(game));
    }
}
