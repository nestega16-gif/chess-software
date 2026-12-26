package software.ulpgc.chess.infrastructure.persistence;

import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.Visibility;
import software.ulpgc.chess.architecture.ports.RoomRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryRoomRepository implements RoomRepository {
    private final Map<String, Room> rooms = new ConcurrentHashMap<>();

    @Override
    public String giveUniqueId() {
        return UUID.randomUUID().toString();
    }

    @Override
    public void add(Room room) {
        rooms.put(room.id(), room);
    }

    @Override
    public Optional<Room> find(String id) {
        return Optional.ofNullable(rooms.get(id));
    }

    @Override
    public void remove(String id) {
        rooms.remove(id);
    }

    @Override
    public List<Room> showPublicRooms() {
        return rooms.values().stream()
                .filter(room -> room.visibility() == Visibility.PUBLIC)
                .toList();
    }
}
