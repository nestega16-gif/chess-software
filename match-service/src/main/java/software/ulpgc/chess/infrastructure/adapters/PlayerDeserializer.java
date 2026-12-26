package software.ulpgc.chess.infrastructure.adapters;

import software.ulpgc.chess.architecture.model.Player;

public interface PlayerDeserializer {
    Player deserialize(String body);
}
