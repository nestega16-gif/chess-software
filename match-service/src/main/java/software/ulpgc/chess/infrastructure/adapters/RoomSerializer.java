package software.ulpgc.chess.infrastructure.adapters;

import software.ulpgc.chess.architecture.model.Room;

import java.util.List;

public interface RoomSerializer {
    String serialize(List<Room> rooms);
}
