package software.ulpgc.chess.Infrastructure.adapters;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import software.ulpgc.chess.Infrastructure.adapters.JsonMoveDeserializer;
import software.ulpgc.chess.architecture.model.Color;
import software.ulpgc.chess.architecture.model.PlayedMove;
import software.ulpgc.chess.architecture.model.PromotionPiece;
import software.ulpgc.chess.architecture.usecases.MovePieceUseCase;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static software.ulpgc.chess.architecture.fixtures.Moves.move;

@DisplayName("JsonMoveDeserializer")
class JsonMoveDeserializerTest {

    private final JsonMoveDeserializer deserializer = new JsonMoveDeserializer();

    @Test
    @DisplayName("lee jugada, color e id de partida")
    void simple_move() {
        MovePieceUseCase.Input input = deserializer.deserialize("g1", "{\"move\":\"e2e4\",\"color\":\"w\"}");
        assertEquals("g1", input.gameId());
        assertEquals(new PlayedMove(move("e2", "e4"), Optional.empty()), input.playedMove());
        assertEquals(Color.White, input.color());
    }

    @Test
    @DisplayName("lee la pieza de promoción")
    void promotion() {
        MovePieceUseCase.Input input = deserializer.deserialize("g1", "{\"move\":\"e2e1n\",\"color\":\"b\"}");
        assertEquals(new PlayedMove(move("e2", "e1"), Optional.of(PromotionPiece.Knight)), input.playedMove());
        assertEquals(Color.Black, input.color());
    }

    @ParameterizedTest
    @DisplayName("rechaza cuerpos mal formados con IllegalArgumentException")
    @ValueSource(strings = {
            "",
            "no es json",
            "{\"move\":\"e2e4\"}",
            "{\"color\":\"w\"}",
            "{\"move\":\"e2e4\",\"color\":\"white\"}",
            "{\"move\":\"e2e9\",\"color\":\"w\"}",
            "{\"move\":\"e7e8k\",\"color\":\"w\"}",
            "{\"move\":\"e4\",\"color\":\"w\"}"
    })
    void malformed(String body) {
        assertThrows(IllegalArgumentException.class, () -> deserializer.deserialize("g1", body));
    }
}
