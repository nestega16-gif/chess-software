package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.domain.game.GameStatus;

public interface GameStatusDeserializer {
    GameStatus deserialize(String value);
}
