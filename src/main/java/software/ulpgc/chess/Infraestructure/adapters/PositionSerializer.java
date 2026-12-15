package software.ulpgc.chess.Infraestructure.adapters;

import software.ulpgc.chess.architecture.model.Position;

public interface PositionSerializer {
    String serialize(Position position);
}
