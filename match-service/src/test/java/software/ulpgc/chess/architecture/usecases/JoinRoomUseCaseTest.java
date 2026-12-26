package software.ulpgc.chess.architecture.usecases;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.fixtures.GameGatewaySpy;
import software.ulpgc.chess.architecture.fixtures.InMemoryMatches;
import software.ulpgc.chess.architecture.fixtures.InMemoryRooms;
import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.Visibility;
import software.ulpgc.chess.architecture.ports.GameGateway;
import software.ulpgc.chess.architecture.usecases.JoinRoomUseCase.Output;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.locks.LockSupport;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("JoinRoomUseCase")
class JoinRoomUseCaseTest {

    private record Input(String roomId, Player guest) implements JoinRoomUseCase.Input {}

    private final InMemoryRooms rooms = new InMemoryRooms();
    private final InMemoryMatches matches = new InMemoryMatches();
    private final GameGatewaySpy games = new GameGatewaySpy();
    private final JoinRoomUseCase joinRoom = new JoinRoomUseCase(rooms, matches, games);
    private final Player ana = new Player("ana");
    private final Player luis = new Player("luis");

    @BeforeEach
    void createRoom() {
        rooms.add(new Room("room-1", ana, Duration.ofMinutes(5), Visibility.PUBLIC));
    }

    @Nested
    @DisplayName("Al entrar un rival")
    class GuestJoins {

        @Test
        @DisplayName("crea la partida: el anfitrión lleva blancas, el rival negras y los dos tienen el tiempo de la sala")
        void creates_match() {
            joinRoom.execute(new Input("room-1", luis));

            Match match = matches.all().getFirst();
            assertEquals(ana, match.whitePlayer());
            assertEquals(luis, match.blackPlayer());
            assertEquals(Duration.ofMinutes(5), match.clock().white());
            assertEquals(Duration.ofMinutes(5), match.clock().black());
            assertFalse(match.hasEnded());
        }

        @Test
        @DisplayName("devuelve el id de la partida, que es el mismo que se crea en game-service")
        void creates_game_with_match_id() {
            Output output = joinRoom.execute(new Input("room-1", luis));

            String matchId = matches.all().getFirst().id();
            assertEquals(new Output.Joined(matchId), output);
            assertEquals(List.of(matchId), games.createdGames());
        }

        @Test
        @DisplayName("la sala desaparece")
        void removes_room() {
            joinRoom.execute(new Input("room-1", luis));

            assertTrue(rooms.find("room-1").isEmpty());
        }

        @Test
        @DisplayName("en una sala privada se entra con su id")
        void private_room() {
            rooms.add(new Room("room-2", ana, Duration.ofMinutes(3), Visibility.PRIVATE));

            assertInstanceOf(Output.Joined.class, joinRoom.execute(new Input("room-2", luis)));
        }

        @Test
        @DisplayName("si lo intentan muchos a la vez, solo entra uno")
        void only_one_guest() {
            JoinRoomUseCase joinRoom = new JoinRoomUseCase(rooms, matches, slowGateway());

            long joined = IntStream.range(0, 20).parallel()
                    .mapToObj(i -> joinRoom.execute(new Input("room-1", new Player("guest-" + i))))
                    .filter(Output.Joined.class::isInstance)
                    .count();

            assertEquals(1, joined);
            assertEquals(1, matches.all().size());
        }

        /** Tarda en responder, para que los demás lleguen mientras la sala sigue abierta. */
        private GameGateway slowGateway() {
            return new GameGatewaySpy() {
                @Override
                public void create(String matchId) { LockSupport.parkNanos(Duration.ofMillis(50).toNanos()); }
            };
        }
    }

    @Nested
    @DisplayName("No crea la partida")
    class NoMatch {

        @Test
        @DisplayName("si la sala no existe")
        void room_not_found() {
            assertEquals(new Output.RoomNotFound(), joinRoom.execute(new Input("missing", luis)));
            assertNothingCreated();
        }

        @Test
        @DisplayName("si quien entra es el anfitrión, y la sala sigue abierta")
        void host_cannot_join() {
            assertEquals(new Output.AlreadyHost(), joinRoom.execute(new Input("room-1", ana)));
            assertNothingCreated();
            assertTrue(rooms.find("room-1").isPresent());
        }

        @Test
        @DisplayName("si game-service falla, y la sala sigue abierta para reintentarlo")
        void game_service_fails() {
            JoinRoomUseCase joinRoom = new JoinRoomUseCase(rooms, matches, failingGateway());

            assertThrows(IllegalStateException.class, () -> joinRoom.execute(new Input("room-1", luis)));
            assertNothingCreated();
            assertTrue(rooms.find("room-1").isPresent());
        }

        private void assertNothingCreated() {
            assertEquals(List.of(), matches.all());
            assertEquals(List.of(), games.createdGames());
        }

        private GameGateway failingGateway() {
            return new GameGatewaySpy() {
                @Override
                public void create(String matchId) { throw new IllegalStateException("game-service no responde"); }
            };
        }
    }
}
