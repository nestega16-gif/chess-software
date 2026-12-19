package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.Game;

import java.util.Map;
import java.util.Optional;

public interface ActiveGameRepository {
    Optional<Game> find(String id);

    Map<String, Game> findAll();

    boolean add(String id, Game game);

    void save(String id, Game game);

    Optional<Game> remove(String id);
}
