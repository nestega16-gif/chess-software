package software.ulpgc.chess.architecture.usecases;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.fixtures.InMemoryRooms;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.Visibility;

import java.time.Duration;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CreateRoomUseCase")
class CreateRoomUseCaseTest {

    private record Input(Player player, Duration matchDuration, Visibility visibility) implements CreateRoomUseCase.Input {}

    private final InMemoryRooms rooms = new InMemoryRooms();
    private final CreateRoomUseCase createRoom = new CreateRoomUseCase(rooms);
    private final Player ana = new Player("ana");

    @Test
    @DisplayName("guarda la sala con los datos pedidos y devuelve su id")
    void stores_room() {
        String id = createRoom.execute(new Input(ana, Duration.ofMinutes(5), Visibility.PRIVATE));

        assertEquals(Optional.of(new Room(id, ana, Duration.ofMinutes(5), Visibility.PRIVATE)), rooms.find(id));
    }

    @Test
    @DisplayName("cada sala tiene un id distinto, aunque la cree el mismo jugador")
    void unique_ids() {
        Input input = new Input(ana, Duration.ofMinutes(5), Visibility.PUBLIC);

        assertNotEquals(createRoom.execute(input), createRoom.execute(input));
    }
}
