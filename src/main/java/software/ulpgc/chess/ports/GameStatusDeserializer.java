package software.ulpgc.chess.ports;

import software.ulpgc.chess.domain.game.GameStatus;

public interface GameStatusDeserializer {
    GameStatus deserialize(String value);
}
