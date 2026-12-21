package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.ports.GameRepository;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ShowAllGamesUseCase implements UseCase<Void, Map<String, Game>> {
    private final GameRepository activeGames;
    private final GameRepository finishedGames;

    public ShowAllGamesUseCase(GameRepository activeGames, GameRepository finishedGames) {
        this.activeGames = activeGames;
        this.finishedGames = finishedGames;
    }

    @Override
    public Map<String, Game> execute(Void input) {
        return Stream.concat(activeGames.findAll().entrySet().stream(), finishedGames.findAll().entrySet().stream())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (active, finished) -> active));
    }
}
