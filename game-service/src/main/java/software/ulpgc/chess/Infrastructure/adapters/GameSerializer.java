package software.ulpgc.chess.Infrastructure.adapters;

import software.ulpgc.chess.architecture.model.Game;

public interface GameSerializer {
    String serialize(Game game);
}
