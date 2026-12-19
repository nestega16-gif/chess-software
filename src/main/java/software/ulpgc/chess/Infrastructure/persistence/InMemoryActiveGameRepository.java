package software.ulpgc.chess.Infrastructure.persistence;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.ports.ActiveGameRepository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryActiveGameRepository implements ActiveGameRepository {
    private final Map<String, Game> games = new ConcurrentHashMap<>();

    @Override
    public Optional<Game> find(String id) {
        return Optional.ofNullable(games.get(id));
    }

    @Override
    public Map<String, Game> findAll() {
        return Map.copyOf(games);
    }

    @Override
    public boolean add(String id, Game game) {
        return games.putIfAbsent(id, game) == null;
    }

    @Override
    public void save(String id, Game game) {
        games.put(id, game);
    }

    @Override
    public Optional<Game> remove(String id) {
        return Optional.ofNullable(games.remove(id));
    }
}
