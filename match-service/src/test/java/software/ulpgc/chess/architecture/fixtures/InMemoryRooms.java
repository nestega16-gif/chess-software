package software.ulpgc.chess.architecture.fixtures;

import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.Visibility;
import software.ulpgc.chess.architecture.ports.RoomRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryRooms implements RoomRepository {
    private final Map<String, Room> rooms = new LinkedHashMap<>();
    private int lastId = 0;

    @Override
    public String giveUniqueId() { return "room-" + ++lastId; }

    @Override
    public void add(Room room) { rooms.put(room.id(), room); }

    @Override
    public Optional<Room> find(String id) { return Optional.ofNullable(rooms.get(id)); }

    @Override
    public void remove(String id) { rooms.remove(id); }

    @Override
    public List<Room> showPublicRooms() {
        return rooms.values().stream().filter(room -> room.visibility() == Visibility.PUBLIC).toList();
    }
}
