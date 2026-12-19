package software.ulpgc.chess.Infrastructure.adapters;

import software.ulpgc.chess.architecture.model.Position;

public interface PositionSerializer {
    String serialize(Position position);
}
