package software.ulpgc.chess.architecture.model.board;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("PieceType")
class PieceTypeTest {

    @ParameterizedTest(name = "''{0}'' -> {1}")
    @CsvSource({"P, Pawn", "R, Rook", "N, Knight", "B, Bishop", "Q, Queen", "K, King"})
    @DisplayName("from y getSymbol son coherentes")
    void should_map_symbol(char symbol, PieceType expected) {
        PieceType type = PieceType.from(symbol);

        assertEquals(expected, type);
        assertEquals(symbol, type.getSymbol());
    }
}
