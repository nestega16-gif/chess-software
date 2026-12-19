package software.ulpgc.chess.Infrastructure.persistence;

import software.ulpgc.chess.architecture.ports.FinishedGameRepository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryFinishedGameRepository implements FinishedGameRepository {
    private final Map<String, String> games = new ConcurrentHashMap<>();

    @Override
    public Optional<String> find(String id) {
        return Optional.ofNullable(games.get(id));
    }

    @Override
    public Map<String, String> findAll() {
        return Map.copyOf(games);
    }

    @Override
    public void add(String id, String pgn) {
        games.put(id, pgn);
    }
}
