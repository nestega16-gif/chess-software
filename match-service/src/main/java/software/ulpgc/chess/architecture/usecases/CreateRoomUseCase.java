package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.Visibility;
import software.ulpgc.chess.architecture.ports.RoomRepository;

import java.time.Duration;

public class CreateRoomUseCase implements UseCase<CreateRoomUseCase.Input, String>{
    private final RoomRepository repository;

    public CreateRoomUseCase(RoomRepository repository) {
        this.repository = repository;
    }

    public interface Input { Player player(); Duration matchDuration(); Visibility visibility(); }

    @Override
    public String execute(Input input) {
        String id = repository.giveUniqueId();
        repository.add(new Room(id, input.player(), input.matchDuration(), input.visibility()));
        return id;
    }
}
