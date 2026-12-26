package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.Room;

import java.util.List;
import java.util.Optional;

public interface RoomRepository {
    String giveUniqueId();
    void add(Room room);
    Optional<Room> find(String id);
    void remove(String id);
    List<Room> showPublicRooms();
}
