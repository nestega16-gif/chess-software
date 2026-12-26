package software.ulpgc.chess.infrastructure.adapters;

import software.ulpgc.chess.architecture.usecases.CreateRoomUseCase;

public interface RoomDeserializer {
    CreateRoomUseCase.Input deserialize(String body);
}
