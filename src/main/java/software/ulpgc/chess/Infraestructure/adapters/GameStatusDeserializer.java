package software.ulpgc.chess.Infraestructure.adapters;

import software.ulpgc.chess.architecture.model.State;

public interface GameStatusDeserializer {
    State deserialize(String value);
}
