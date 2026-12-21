package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.ports.GameRepository;

import java.util.Optional;

public class ShowPositionUseCase implements UseCase<String, Optional<Position>> {
    private final GameRepository activeGames;

    public ShowPositionUseCase(GameRepository activeGames) {
        this.activeGames = activeGames;
    }

    @Override
    public Optional<Position> execute(String id) {
        return activeGames.find(id).map(Game::position);
    }
}
