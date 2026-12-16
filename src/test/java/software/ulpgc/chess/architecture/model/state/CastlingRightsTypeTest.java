package software.ulpgc.chess.architecture.model.state;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("CastlingRightsType")
class CastlingRightsTypeTest {

    @ParameterizedTest(name = "''{0}'' -> {1}")
    @CsvSource({"K, WhiteKingSide", "Q, WhiteQueenSide", "k, BlackKingSide", "q, BlackQueenSide"})
    @DisplayName("fromSymbol y getSymbol son coherentes")
    void should_map_symbol(char symbol, CastlingRightsType expected) {
        CastlingRightsType type = CastlingRightsType.fromSymbol(symbol);

        assertEquals(expected, type);
        assertEquals(symbol, type.getSymbol());
    }
}
