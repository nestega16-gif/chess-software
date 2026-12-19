package software.ulpgc.chess.Infrastructure.adapters;

import software.ulpgc.chess.architecture.model.Board;

public interface BoardDeserializer {
    Board   deserialize(String value);
}
