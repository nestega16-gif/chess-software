package software.ulpgc.chess.architecture.model.board;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("Square")
class SquareTest {

    @ParameterizedTest(name = "''{0}'' -> {1}{2}")
    @CsvSource({"a1, A, R1", "e4, E, R4", "h8, H, R8", "d7, D, R7"})
    @DisplayName("from interpreta la notación algebraica")
    void should_parse_notation(String notation, File file, Rank rank) {
        assertEquals(new Square(file, rank), Square.from(notation));
    }

    @ParameterizedTest(name = "''{0}''")
    @CsvSource({"a1", "b2", "e4", "g6", "h8"})
    @DisplayName("getNotation devuelve la notación de la que se creó")
    void should_round_trip_notation(String notation) {
        assertEquals(notation, Square.from(notation).getNotation());
    }

    @Test
    @DisplayName("of(i, j) usa índices 0-based: i = fila, j = columna")
    void should_build_from_indexes() {
        assertEquals(Square.from("a1"), Square.of(0, 0));
        assertEquals(Square.from("h1"), Square.of(0, 7));
        assertEquals(Square.from("a8"), Square.of(7, 0));
        assertEquals(Square.from("e4"), Square.of(3, 4));
    }
}
