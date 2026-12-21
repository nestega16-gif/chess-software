package software.ulpgc.chess.architecture.model.board;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("File")
class FileTest {

    @ParameterizedTest(name = "''{0}'' -> {1} (valor {2})")
    @CsvSource({"a, A, 1", "b, B, 2", "c, C, 3", "d, D, 4", "e, E, 5", "f, F, 6", "g, G, 7", "h, H, 8"})
    @DisplayName("from, getSymbol y getValue son coherentes")
    void should_map_symbol_and_value(char symbol, File expected, int value) {
        File file = File.from(symbol);

        assertEquals(expected, file);
        assertEquals(symbol, file.getSymbol());
        assertEquals(value, file.getValue());
    }
}
