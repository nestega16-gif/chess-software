package software.ulpgc.chess.architecture.domain.rules;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Position;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.chess.architecture.fixtures.Moves.move;
import static software.ulpgc.chess.architecture.fixtures.PositionBuilder.position;

@DisplayName("ExistsPieceAtOriginRule")
class ExistsPieceAtOriginRuleTest {

    private final Position position = position().with("e1", "K").with("e8", "k").with("e2", "P").build();
    private final ExistsPieceAtOriginRule rule = new ExistsPieceAtOriginRule(position);

    @Test
    @DisplayName("acepta si hay una pieza en el origen")
    void piece_at_origin() {
        assertTrue(rule.isValid(move("e2", "e3")));
    }

    @Test
    @DisplayName("rechaza si el origen está vacío, aunque el destino esté ocupado")
    void empty_origin() {
        assertFalse(rule.isValid(move("d3", "e2")));
    }
}
