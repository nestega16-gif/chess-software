package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.Game;

import java.util.Map;
import java.util.Optional;

public interface GameRepository {
    boolean exists(String id);
    Optional<Game> find(String id);
    Optional<String> findAsString(String id);

    Map<String, Game> findAll();
    Map<String, String> findAllAsString();

    boolean add(String id, Game game);

    void update(String id, Game game);

    Optional<Game> remove(String id);
}
