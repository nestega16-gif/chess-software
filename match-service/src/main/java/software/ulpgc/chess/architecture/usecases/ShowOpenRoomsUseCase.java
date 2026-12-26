package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.ports.RoomRepository;

import java.util.List;

public class ShowOpenRoomsUseCase implements UseCase<Void, List<Room>> {
    private final RoomRepository repository;

    public ShowOpenRoomsUseCase(RoomRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Room> execute(Void input) {
        return repository.showPublicRooms();
    }
}
