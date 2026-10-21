package software.ulpgc.chess.ports;

import software.ulpgc.chess.domain.game.Position;

public interface PositionSerializer {
    String serialize(Position position);
}
