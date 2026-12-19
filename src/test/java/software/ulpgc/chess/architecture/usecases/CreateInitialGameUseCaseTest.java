package software.ulpgc.chess.architecture.usecases;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.Infrastructure.persistence.InMemoryActiveGameRepository;
import software.ulpgc.chess.architecture.model.Game;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CreateInitialGameUseCase")
class CreateInitialGameUseCaseTest {

    private final InMemoryActiveGameRepository repository = new InMemoryActiveGameRepository();
    private final CreateInitialGameUseCase createGame = new CreateInitialGameUseCase(repository);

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
}
