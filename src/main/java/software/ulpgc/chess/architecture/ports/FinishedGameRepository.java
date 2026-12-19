package software.ulpgc.chess.architecture.ports;

import java.util.Map;
import java.util.Optional;

public interface FinishedGameRepository {
    Optional<String> find(String id);

    Map<String, String> findAll();

    void add(String id, String pgn);
}
