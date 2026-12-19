package software.ulpgc.chess.Infrastructure.adapters;

import software.ulpgc.chess.architecture.model.State;

public interface GameStatusSerializer {
    String serialize(State gameStatus);
}
