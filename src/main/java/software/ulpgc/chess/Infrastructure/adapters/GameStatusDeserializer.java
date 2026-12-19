package software.ulpgc.chess.Infrastructure.adapters;

import software.ulpgc.chess.architecture.model.State;

public interface GameStatusDeserializer {
    State deserialize(String value);
}
