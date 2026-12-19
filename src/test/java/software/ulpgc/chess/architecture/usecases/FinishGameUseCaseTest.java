package software.ulpgc.chess.architecture.usecases;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.Infrastructure.persistence.InMemoryActiveGameRepository;
import software.ulpgc.chess.Infrastructure.persistence.InMemoryFinishedGameRepository;
import software.ulpgc.chess.architecture.model.Game;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("FinishGameUseCase")
class FinishGameUseCaseTest {

    private final InMemoryActiveGameRepository activeGames = new InMemoryActiveGameRepository();
    private final InMemoryFinishedGameRepository finishedGames = new InMemoryFinishedGameRepository();
    private final FinishGameUseCase finishGame = new FinishGameUseCase(activeGames, finishedGames, game -> "1.e4");

    @Test
    @DisplayName("saca la partida de las activas y archiva su PGN")
    void archives_game() {
        activeGames.add("match-1", Game.initialGame());

        assertEquals(Optional.of("1.e4"), finishGame.execute("match-1"));
        assertEquals(Optional.empty(), activeGames.find("match-1"));
        assertEquals(Optional.of("1.e4"), finishedGames.find("match-1"));
    }

    @Test
    @DisplayName("no hace nada si la partida no está activa")
    void unknown_game() {
        assertEquals(Optional.empty(), finishGame.execute("missing"));
        assertTrue(finishedGames.findAll().isEmpty());
    }
}
