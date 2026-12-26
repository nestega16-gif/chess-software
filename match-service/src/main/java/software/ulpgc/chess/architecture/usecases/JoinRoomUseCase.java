package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.ports.GameGateway;
import software.ulpgc.chess.architecture.ports.MatchRepository;
import software.ulpgc.chess.architecture.ports.RoomRepository;

import java.time.Duration;
import java.time.Instant;

public class JoinRoomUseCase implements UseCase<JoinRoomUseCase.Input, JoinRoomUseCase.Output> {
    private final RoomRepository roomRepository;
    private final MatchRepository matchRepository;
    private final GameGateway gameGateway;

    public JoinRoomUseCase(RoomRepository roomRepository, MatchRepository matchRepository, GameGateway gameGateway) {
        this.roomRepository = roomRepository;
        this.matchRepository = matchRepository;
        this.gameGateway = gameGateway;
    }

    public interface Input { String roomId(); Player guest(); }

    public sealed interface Output {
        record Joined(String matchId) implements Output {}
        record RoomNotFound() implements Output {}
        record AlreadyHost() implements Output {}
    }

    @Override
    public synchronized Output execute(Input input) {
        return roomRepository.find(input.roomId())
                .map(room -> join(room, input.guest()))
                .orElseGet(Output.RoomNotFound::new);
    }

    private Output join(Room room, Player guest) {
        if (room.isHostedBy(guest)) return new Output.AlreadyHost();
        return new Output.Joined(startMatch(room, guest));
    }

    private String startMatch(Room room, Player guest) {
        CreateMatchUseCase createMatch = new CreateMatchUseCase(matchRepository, gameGateway);
        String matchId = createMatch.execute(new MatchInput(room.id(), room.host(), guest, room.matchDuration()));
        roomRepository.remove(room.id());
        return matchId;
    }

    private record MatchInput(String id, Player host, Player guest, Duration matchDuration) implements CreateMatchUseCase.Input {}

    public static class CreateMatchUseCase implements UseCase<CreateMatchUseCase.Input, String>{
        private final MatchRepository repository;
        private final GameGateway gameGateway;

        public CreateMatchUseCase(MatchRepository repository, GameGateway gameGateway) {
            this.repository = repository;
            this.gameGateway = gameGateway;
        }

        public interface Input {
            String id();
            Player host();
            Player guest();
            Duration matchDuration();
        }

        @Override
        public String execute(Input input) {
            gameGateway.create(input.id());
            repository.add(Match.initial(input.id(), Instant.now(), input.host(), input.guest(), input.matchDuration()));
            return input.id();
        }
    }
}
