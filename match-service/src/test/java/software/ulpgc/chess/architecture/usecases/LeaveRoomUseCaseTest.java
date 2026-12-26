package software.ulpgc.chess.architecture.usecases;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.fixtures.InMemoryRooms;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.Visibility;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("LeaveRoomUseCase")
class LeaveRoomUseCaseTest {

    private record Input(String roomId, Player player) implements LeaveRoomUseCase.Input {}

    private final InMemoryRooms rooms = new InMemoryRooms();
    private final LeaveRoomUseCase leaveRoom = new LeaveRoomUseCase(rooms);
    private final Player ana = new Player("ana");

    @BeforeEach
    void createRoom() {
        rooms.add(new Room("room-1", ana, Duration.ofMinutes(5), Visibility.PUBLIC));
    }

    @Test
    @DisplayName("si se va el anfitrión, la sala desaparece")
    void host_leaves() {
        assertEquals(LeaveRoomUseCase.Output.SUCCESS, leaveRoom.execute(new Input("room-1", ana)));
        assertTrue(rooms.find("room-1").isEmpty());
    }

    @Test
    @DisplayName("quien no es el anfitrión no puede cerrar la sala")
    void other_player_cannot_close_it() {
        assertEquals(LeaveRoomUseCase.Output.NOT_THE_HOST, leaveRoom.execute(new Input("room-1", new Player("luis"))));
        assertTrue(rooms.find("room-1").isPresent());
    }

    @Test
    @DisplayName("la sala no existe")
    void room_not_found() {
        assertEquals(LeaveRoomUseCase.Output.ROOM_NOT_FOUND, leaveRoom.execute(new Input("missing", ana)));
    }
}
