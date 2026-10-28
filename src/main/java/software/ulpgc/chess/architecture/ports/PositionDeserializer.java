package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.domain.game.Position;

public interface PositionDeserializer {
    Position deserialize(String position);
}
