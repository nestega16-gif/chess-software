package software.ulpgc.chess.architecture.usecases;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.fixtures.InMemoryRooms;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.Visibility;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ShowOpenRoomsUseCase")
class ShowOpenRoomsUseCaseTest {

    private final InMemoryRooms rooms = new InMemoryRooms();
    private final ShowOpenRoomsUseCase showOpenRooms = new ShowOpenRoomsUseCase(rooms);

    private static Room room(String id, Visibility visibility) {
        return new Room(id, new Player("ana"), Duration.ofMinutes(5), visibility);
    }

    @Test
    @DisplayName("muestra las salas públicas y oculta las privadas")
    void only_public_rooms() {
        rooms.add(room("public-1", Visibility.PUBLIC));
        rooms.add(room("private-1", Visibility.PRIVATE));
        rooms.add(room("public-2", Visibility.PUBLIC));

        assertEquals(List.of(room("public-1", Visibility.PUBLIC), room("public-2", Visibility.PUBLIC)), showOpenRooms.execute(null));
    }

    @Test
    @DisplayName("sin salas devuelve una lista vacía")
    void no_rooms() {
        assertEquals(List.of(), showOpenRooms.execute(null));
    }
}
