package software.ulpgc.chess.infrastructure.adapters;

import software.ulpgc.chess.architecture.usecases.MovePieceUseCase;

public interface MoveDeserializer {
    MovePieceUseCase.Input deserialize(String matchId, String body);
}
