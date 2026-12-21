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

@DisplayName("FinishGameUseCase")
class FinishGameUseCaseTest {

    private final InMemoryGameRepository activeGames = new InMemoryGameRepository(new PgnGameSerializer());
    private final InMemoryFinishedGameRepository finishedGames = new InMemoryFinishedGameRepository(new PgnGameSerializer(), new PgnGameDeserializer());
    private final FinishGameUseCase finishGame = new FinishGameUseCase(activeGames, finishedGames);

    @Test
    @DisplayName("saca la partida de las activas y la archiva")
    void archives_game() {
        activeGames.add("match-1", Game.initialGame());

        assertEquals(Optional.of(Game.initialGame()), finishGame.execute("match-1"));
        assertEquals(Optional.empty(), activeGames.find("match-1"));
        assertEquals(Optional.of(Game.initialGame()), finishedGames.find("match-1"));
    }

    @Test
    @DisplayName("no hace nada si la partida no está activa")
    void unknown_game() {
        assertEquals(Optional.empty(), finishGame.execute("missing"));
        assertTrue(finishedGames.findAll().isEmpty());
    }
}
