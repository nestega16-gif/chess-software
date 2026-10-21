package software.ulpgc.chess.ports;

import software.ulpgc.chess.domain.game.GameStatus;

public interface GameStatusSerializer {
    String serialize(GameStatus gameStatus);
}
