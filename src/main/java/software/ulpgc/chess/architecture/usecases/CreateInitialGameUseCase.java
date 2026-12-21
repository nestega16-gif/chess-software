package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.ports.GameRepository;

import java.util.Optional;


public class CreateInitialGameUseCase implements UseCase<String, Optional<Game>> {

    private final GameRepository activeGameRepository;
    private final GameRepository finishedGameRepository;

    public CreateInitialGameUseCase(GameRepository activeGameRepository, GameRepository finishedGameRepository) {
        this.activeGameRepository = activeGameRepository;
        this.finishedGameRepository = finishedGameRepository;
    }


    @Override
    public Optional<Game> execute(String id) {
        if(finishedGameRepository.exists(id)) return Optional.empty();
        Game game = Game.initialGame();
        return activeGameRepository.add(id, game) ? Optional.of(game) : Optional.empty();
    }
}
