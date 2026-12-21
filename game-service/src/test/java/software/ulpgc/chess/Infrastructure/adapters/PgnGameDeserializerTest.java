package software.ulpgc.chess.Infrastructure.adapters;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.MoveExecutor;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.PlayedMove;
import software.ulpgc.chess.architecture.model.PromotionPiece;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.chess.architecture.fixtures.Moves.move;

@DisplayName("PgnGameDeserializer")
class PgnGameDeserializerTest {

    private final PgnGameDeserializer deserializer = new PgnGameDeserializer();
    private final PgnGameSerializer serializer = new PgnGameSerializer();

    @Test
    @DisplayName("un texto vacío es la partida inicial")
    void empty_text() {
        assertEquals(Game.initialGame(), deserializer.deserialize(""));
    }

    @Test
    @DisplayName("reconstruye las jugadas y la posición")
    void rebuilds_moves() {
        assertEquals(play("e2e4", "e7e5", "g1f3", "b8c6"), deserializer.deserialize("1.e4 e5 2.Nf3 Nc6"));
    }

    @ParameterizedTest
    @DisplayName("ida y vuelta: deserializar lo serializado da el mismo texto")
    @ValueSource(strings = {
            "1.e4 d5 2.exd5",
            "1.e4 a6 2.e5 d5 3.exd6",
            "1.e4 e5 2.Nf3 Nc6 3.Bc4 Nf6 4.O-O",
            "1.d4 d5 2.Nc3 Nc6 3.Bf4 Bf5 4.Qd2 Qd7 5.O-O-O O-O-O",
            "1.Nf3 e5 2.d3 e4 3.Nbd2",
            "1.h4 g5 2.hxg5 h6 3.gxh6 Nf6 4.h7 Ng8 5.hxg8=N",
            "1.f3 e5 2.g4 Qh4#",
            "1.e4 e5 2.f4 exf4 3.Bc4 Qh4+ 4.Kf1 b5 5.Bxb5 Nf6 6.Nf3 Qh6 7.d3 Nh5 8.Nh4 Qg5 "
                    + "9.Nf5 c6 10.g4 Nf6 11.Rg1 cxb5 12.h4 Qg6 13.h5 Qg5 14.Qf3 Ng8 15.Bxf4 Qf6 "
                    + "16.Nc3 Bc5 17.Nd5 Qxb2 18.Bd6 Bxg1 19.e5 Qxa1+ 20.Ke2 Na6 21.Nxg7+ Kd8 "
                    + "22.Qf6+ Nxf6 23.Be7#"
    })
    void round_trip(String pgn) {
        assertEquals(pgn, serializer.serialize(deserializer.deserialize(pgn)));
    }

    @Test
    @DisplayName("guarda la pieza de promoción elegida")
    void promotion_piece() {
        assertEquals(Optional.of(PromotionPiece.Knight),
                deserializer.deserialize("1.h4 g5 2.hxg5 h6 3.gxh6 Nf6 4.h7 Ng8 5.hxg8=N").moves().get(8).promotionPiece());
    }

    @ParameterizedTest
    @DisplayName("rechaza jugadas mal escritas o ilegales")
    @ValueSource(strings = {"1.e5", "1.Ke2", "1.e4 zz"})
    void invalid(String pgn) {
        assertThrows(IllegalArgumentException.class, () -> deserializer.deserialize(pgn));
    }

    private static Game play(String... moves) {
        Game game = Game.initialGame();
        for (String m : moves)
            game = new MoveExecutor(game).execute(new PlayedMove(move(m.substring(0, 2), m.substring(2, 4)), Optional.empty()));
        return game;
    }
}
