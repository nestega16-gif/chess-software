package software.ulpgc.chess.Infrastructure.persistence;

import software.ulpgc.chess.Infrastructure.adapters.GameSerializer;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.ports.GameRepository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryGameRepository implements GameRepository {
    private final Map<String, Game> games = new ConcurrentHashMap<>();
    private final GameSerializer serializer;

    public InMemoryGameRepository(GameSerializer serializer) {
        this.serializer = serializer;
    }

    @Override
    public boolean exists(String id) {
        return games.containsKey(id);
    }

    @Override
    public Optional<Game> find(String id) {
        return Optional.ofNullable(games.get(id));
    }

    @Override
    public Optional<String> findAsString(String id) {
        return find(id).map(serializer::serialize);
    }

    @Override
    public Map<String, Game> findAll() {
        return Map.copyOf(games);
    }

    @Override
    public Map<String, String> findAllAsString() {
        return games.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, game -> serializer.serialize(game.getValue())));
    }

    @Override
    public boolean add(String id, Game game) {
        return games.putIfAbsent(id, game) == null;
    }

    @Override
    public void update(String id, Game game) {
        games.put(id, game);
    }

    @Override
    public Optional<Game> remove(String id) {
        return Optional.ofNullable(games.remove(id));
    }
}
