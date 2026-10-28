package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.domain.game.GameStatus;

public interface GameStatusSerializer {
    String serialize(GameStatus gameStatus);
}
