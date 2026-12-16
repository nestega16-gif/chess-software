package software.ulpgc.chess.architecture.model.state;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.ulpgc.chess.architecture.model.state.CastlingRightsType.*;

@DisplayName("CastlingRights")
class CastlingRightsTest {

    @Test
    @DisplayName("from(\"KQkq\") contiene los cuatro derechos en orden")
    void should_parse_all_rights() {
        assertEquals(List.of(WhiteKingSide, WhiteQueenSide, BlackKingSide, BlackQueenSide),
                CastlingRights.from("KQkq").castlingRightsTypes());
    }

    @Test
    @DisplayName("from con derechos parciales solo contiene esos derechos")
    void should_parse_partial_rights() {
        assertEquals(List.of(WhiteQueenSide, BlackKingSide),
                CastlingRights.from("Qk").castlingRightsTypes());
    }
}
