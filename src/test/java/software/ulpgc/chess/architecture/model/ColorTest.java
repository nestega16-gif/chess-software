package software.ulpgc.chess.architecture.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("Color")
class ColorTest {

    @ParameterizedTest(name = "''{0}'' -> {1}")
    @CsvSource({"w, White", "b, Black"})
    @DisplayName("from y getSymbol son coherentes")
    void should_map_symbol(char symbol, Color expected) {
        Color color = Color.from(symbol);

        assertEquals(expected, color);
        assertEquals(symbol, color.getSymbol());
    }
}
