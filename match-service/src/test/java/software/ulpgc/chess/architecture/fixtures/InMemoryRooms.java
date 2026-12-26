package software.ulpgc.chess.architecture.fixtures;

import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.Visibility;
import software.ulpgc.chess.architecture.ports.RoomRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Doble de RoomRepository para los tests: guarda las salas en memoria y da ids previsibles (room-1, room-2...). */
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
