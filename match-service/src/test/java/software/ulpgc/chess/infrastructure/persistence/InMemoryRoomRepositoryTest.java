package software.ulpgc.chess.infrastructure.persistence;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.Visibility;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("InMemoryRoomRepository")
class InMemoryRoomRepositoryTest {

    private final InMemoryRoomRepository rooms = new InMemoryRoomRepository();

    private static Room room(String id, Visibility visibility) {
        return new Room(id, new Player("ana"), Duration.ofMinutes(5), visibility);
    }

    @Test
    @DisplayName("cada id es distinto")
    void unique_ids() {
        assertNotEquals(rooms.giveUniqueId(), rooms.giveUniqueId());
    }

    @Test
    @DisplayName("encuentra lo guardado, y deja de encontrarlo al borrarlo")
    void add_find_remove() {
        rooms.add(room("r1", Visibility.PRIVATE));
        assertEquals(Optional.of(room("r1", Visibility.PRIVATE)), rooms.find("r1"));

        rooms.remove("r1");
        assertEquals(Optional.empty(), rooms.find("r1"));
    }

    @Test
    @DisplayName("solo lista las salas públicas")
    void only_public_rooms() {
        rooms.add(room("r1", Visibility.PUBLIC));
        rooms.add(room("r2", Visibility.PRIVATE));

        assertEquals(List.of(room("r1", Visibility.PUBLIC)), rooms.showPublicRooms());
    }
}
