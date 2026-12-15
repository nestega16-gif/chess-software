package software.ulpgc.chess.Infraestructure.adapters;

import software.ulpgc.chess.architecture.model.Position;

public interface PositionDeserializer {
    Position deserialize(String position);
}
