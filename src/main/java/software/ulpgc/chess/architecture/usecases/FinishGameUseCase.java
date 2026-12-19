package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.ports.ActiveGameRepository;
import software.ulpgc.chess.architecture.ports.FinishedGameRepository;
import software.ulpgc.chess.architecture.ports.GameSerializer;

import java.util.Optional;

public class FinishGameUseCase implements UseCase<String, Optional<String>> {
    private final ActiveGameRepository activeGames;
    private final FinishedGameRepository finishedGames;
    private final GameSerializer serializer;

    public FinishGameUseCase(ActiveGameRepository activeGames, FinishedGameRepository finishedGames, GameSerializer serializer) {
        this.activeGames = activeGames;
        this.finishedGames = finishedGames;
        this.serializer = serializer;
    }

    @Override
    public Optional<String> execute(String id) {
        return activeGames.remove(id).map(serializer::serialize).map(gameString -> save(id, gameString));
    }

    private String save(String id, String gameString) {
        finishedGames.add(id, gameString);
        return gameString;
    }
}
