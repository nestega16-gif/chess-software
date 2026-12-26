package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.ports.RoomRepository;

public class LeaveRoomUseCase implements UseCase<LeaveRoomUseCase.Input, LeaveRoomUseCase.Output> {
    private final RoomRepository repository;

    public LeaveRoomUseCase(RoomRepository repository) {
        this.repository = repository;
    }

    public interface Input { String roomId(); Player player(); }

    public enum Output { SUCCESS, ROOM_NOT_FOUND, NOT_THE_HOST }

    @Override
    public Output execute(Input input) {
        return repository.find(input.roomId())
                .map(room -> leave(room, input.player()))
                .orElse(Output.ROOM_NOT_FOUND);
    }

    private Output leave(Room room, Player player) {
        if (!room.isHostedBy(player)) return Output.NOT_THE_HOST;
        repository.remove(room.id());
        return Output.SUCCESS;
    }
}
