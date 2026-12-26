package software.ulpgc.chess.infrastructure.adapters;

import com.google.gson.Gson;
import software.ulpgc.chess.architecture.model.Room;

import java.util.List;

public class JsonRoomSerializer implements RoomSerializer {
    private final Gson gson = new Gson();

    private record RoomJson(String id, String host, long minutes) {}

    @Override
    public String serialize(List<Room> rooms) {
        return gson.toJson(rooms.stream().map(this::toJson).toList());
    }

    private RoomJson toJson(Room room) {
        return new RoomJson(room.id(), room.host().id(), room.matchDuration().toMinutes());
    }
}
