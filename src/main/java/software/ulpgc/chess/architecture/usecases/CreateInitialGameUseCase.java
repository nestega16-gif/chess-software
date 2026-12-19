package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.ports.ActiveGameRepository;

import java.util.Optional;


public class CreateInitialGameUseCase implements UseCase<String, Optional<Game>> {

    private final ActiveGameRepository repository;

    public CreateInitialGameUseCase(ActiveGameRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Game> execute(String id) {
        Game game = Game.initialGame();
        return repository.add(id, game) ? Optional.of(game) : Optional.empty();
    }
}
