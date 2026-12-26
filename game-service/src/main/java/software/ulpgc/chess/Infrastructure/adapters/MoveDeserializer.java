package software.ulpgc.chess.Infrastructure.adapters;

import software.ulpgc.chess.architecture.usecases.MovePieceUseCase;

public interface MoveDeserializer {
    MovePieceUseCase.Input deserialize(String gameId, String body);
}
