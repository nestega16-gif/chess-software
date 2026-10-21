package software.ulpgc.chess.ports;

import software.ulpgc.chess.domain.game.Position;

public interface PositionDeserializer {
    Position deserialize(String position);
}
