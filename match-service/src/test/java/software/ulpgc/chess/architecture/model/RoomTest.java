package software.ulpgc.chess.architecture.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Room")
class RoomTest {

    private final Room room = new Room("room-1", new Player("ana"), Duration.ofMinutes(5), Visibility.PUBLIC);

    @Test
    @DisplayName("reconoce a su anfitrión por el id del jugador")
    void hosted_by_host() {
        assertTrue(room.isHostedBy(new Player("ana")));
    }

    @Test
    @DisplayName("otro jugador no es el anfitrión")
    void not_hosted_by_other() {
        assertFalse(room.isHostedBy(new Player("luis")));
    }
}
