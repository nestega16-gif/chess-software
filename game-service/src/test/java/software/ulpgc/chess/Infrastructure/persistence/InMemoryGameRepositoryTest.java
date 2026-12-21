package software.ulpgc.chess.Infrastructure.persistence;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Game;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static software.ulpgc.chess.architecture.fixtures.Moves.move;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("InMemoryGameRepository")
class InMemoryGameRepositoryTest {

    private final InMemoryGameRepository repository = new InMemoryGameRepository(game -> "pgn");

    @Test
    @DisplayName("add no sobrescribe una partida existente")
    void add_does_not_overwrite() {
        assertTrue(repository.add("match-1", Game.initialGame()));
        assertFalse(repository.add("match-1", Game.initialGame()));
    }

    @Test
    @DisplayName("update sustituye la partida guardada")
    void update_replaces_game() {
        Game updated = new Game(List.of(), Game.initialGame().position().after(move("e2", "e4")));
        repository.add("match-1", Game.initialGame());
        repository.update("match-1", updated);

        assertEquals(Optional.of(updated), repository.find("match-1"));
    }

    @Test
    @DisplayName("devuelve las partidas serializadas")
    void as_string() {
        repository.add("match-1", Game.initialGame());

        assertEquals(Optional.of("pgn"), repository.findAsString("match-1"));
        assertEquals(Optional.empty(), repository.findAsString("missing"));
        assertEquals(Map.of("match-1", "pgn"), repository.findAllAsString());
    }

    @Test
    @DisplayName("remove saca la partida y la devuelve")
    void remove_returns_game() {
        repository.add("match-1", Game.initialGame());

        assertEquals(Optional.of(Game.initialGame()), repository.remove("match-1"));
        assertEquals(Optional.empty(), repository.find("match-1"));
    }

    @Test
    @DisplayName("exists indica si hay una partida con ese id")
    void exists() {
        repository.add("match-1", Game.initialGame());

        assertTrue(repository.exists("match-1"));
        assertFalse(repository.exists("missing"));
    }
}
