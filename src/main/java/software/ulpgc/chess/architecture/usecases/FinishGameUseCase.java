package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.ports.GameRepository;

import java.util.Optional;

public class FinishGameUseCase implements UseCase<String, Optional<Game>> {
    private final GameRepository activeGames;
    private final GameRepository finishedGames;

    public FinishGameUseCase(GameRepository activeGames, GameRepository finishedGames) {
        this.activeGames = activeGames;
        this.finishedGames = finishedGames;
    }

    @Override
    public Optional<Game> execute(String id) {
        return activeGames.remove(id).map(game -> add(id, game));
    }

    private Game add(String id, Game game) {
        finishedGames.add(id, game);
        return game;
    }
}
