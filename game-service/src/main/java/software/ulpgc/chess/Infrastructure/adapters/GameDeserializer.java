package software.ulpgc.chess.Infrastructure.adapters;

import software.ulpgc.chess.architecture.model.Game;

public interface GameDeserializer {
    Game deserialize(String text);
}
