package software.ulpgc.chess.Infrastructure.persistence;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.Infrastructure.adapters.PgnGameDeserializer;
import software.ulpgc.chess.Infrastructure.adapters.PgnGameSerializer;
import software.ulpgc.chess.architecture.domain.MoveExecutor;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.PlayedMove;

import java.util.Map;
import java.util.Optional;

import static software.ulpgc.chess.architecture.fixtures.Moves.move;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("InMemoryFinishedGameRepository")
class InMemoryFinishedGameRepositoryTest {

    private final InMemoryFinishedGameRepository repository =
            new InMemoryFinishedGameRepository(new PgnGameSerializer(), new PgnGameDeserializer());
    private final Game game = new MoveExecutor(Game.initialGame()).execute(new PlayedMove(move("e2", "e4"), Optional.empty()));

    @Test
    @DisplayName("guarda el PGN y devuelve la partida reconstruida")
    void stores_pgn_and_returns_game() {
        assertTrue(repository.add("match-1", game));

        assertEquals(Optional.of("1.e4"), repository.findAsString("match-1"));
        assertEquals(Optional.of(game), repository.find("match-1"));
        assertEquals(Map.of("match-1", "1.e4"), repository.findAllAsString());
        assertEquals(Map.of("match-1", game), repository.findAll());
    }

    @Test
    @DisplayName("add no sobrescribe y remove devuelve la partida")
    void add_and_remove() {
        repository.add("match-1", game);

        assertFalse(repository.add("match-1", Game.initialGame()));
        assertEquals(Optional.of(game), repository.remove("match-1"));
        assertEquals(Optional.empty(), repository.find("match-1"));
    }

    @Test
    @DisplayName("exists indica si hay una partida con ese id")
    void exists() {
        repository.add("match-1", game);

        assertTrue(repository.exists("match-1"));
        assertFalse(repository.exists("missing"));
    }
}
