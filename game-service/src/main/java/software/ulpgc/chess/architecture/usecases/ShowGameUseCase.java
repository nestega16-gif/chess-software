package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.ports.GameRepository;

import java.util.Optional;

public class ShowGameUseCase implements UseCase<String, Optional<Game>> {
    private final GameRepository activeGames;
    private final GameRepository finishedGames;

    public ShowGameUseCase(GameRepository activeGames, GameRepository finishedGames) {
        this.activeGames = activeGames;
        this.finishedGames = finishedGames;
    }

    @Override
    public Optional<Game> execute(String id) {
        return activeGames.find(id).or(() -> finishedGames.find(id));
    }
}
