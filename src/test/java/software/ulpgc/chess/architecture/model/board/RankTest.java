package software.ulpgc.chess.architecture.model.board;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("Rank")
class RankTest {

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({"1, R1", "2, R2", "3, R3", "4, R4", "5, R5", "6, R6", "7, R7", "8, R8"})
    @DisplayName("from y getValue son coherentes")
    void should_map_value(int value, Rank expected) {
        Rank rank = Rank.from(value);

        assertEquals(expected, rank);
        assertEquals(value, rank.getValue());
    }
}
