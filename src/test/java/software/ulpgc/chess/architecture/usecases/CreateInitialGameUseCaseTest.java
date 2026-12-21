package software.ulpgc.chess.architecture.usecases;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.Infrastructure.adapters.PgnGameSerializer;
import software.ulpgc.chess.Infrastructure.persistence.InMemoryGameRepository;
import software.ulpgc.chess.Infrastructure.persistence.InMemoryFinishedGameRepository;
import software.ulpgc.chess.Infrastructure.adapters.PgnGameDeserializer;
import software.ulpgc.chess.architecture.model.Game;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CreateInitialGameUseCase")
class CreateInitialGameUseCaseTest {

    private final InMemoryGameRepository repository = new InMemoryGameRepository(new PgnGameSerializer());
    private final InMemoryFinishedGameRepository finishedGames = new InMemoryFinishedGameRepository(new PgnGameSerializer(), new PgnGameDeserializer());
    private final CreateInitialGameUseCase createGame = new CreateInitialGameUseCase(repository, finishedGames);

    @Test
    @DisplayName("crea una partida inicial, sin movimientos, con el id del match y la guarda")
    void creates_initial_game() {
        assertEquals(Optional.of(Game.initialGame()), createGame.execute("match-1"));
        assertEquals(Optional.of(Game.initialGame()), repository.find("match-1"));
    }

    @Test
    @DisplayName("no sobrescribe una partida que ya existe")
    void does_not_overwrite_existing_game() {
        createGame.execute("match-1");

        assertEquals(Optional.empty(), createGame.execute("match-1"));
    }

    @Test
    @DisplayName("no reutiliza el id de una partida terminada")
    void rejects_finished_id() {
        finishedGames.add("match-1", Game.initialGame());

        assertEquals(Optional.empty(), createGame.execute("match-1"));
        assertEquals(Optional.empty(), repository.find("match-1"));
    }
}
