package software.ulpgc.chess.Infrastructure.persistence;

import software.ulpgc.chess.Infrastructure.adapters.GameDeserializer;
import software.ulpgc.chess.Infrastructure.adapters.GameSerializer;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.ports.GameRepository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;


public class InMemoryFinishedGameRepository implements GameRepository {
    private final Map<String, String> games = new ConcurrentHashMap<>();
    private final GameSerializer serializer;
    private final GameDeserializer deserializer;

    public InMemoryFinishedGameRepository(GameSerializer serializer, GameDeserializer deserializer) {
        this.serializer = serializer;
        this.deserializer = deserializer;
    }

    @Override
    public boolean exists(String id) {
        return games.containsKey(id);
    }

    @Override
    public Optional<Game> find(String id) {
        return findAsString(id).map(deserializer::deserialize);
    }

    @Override
    public Optional<String> findAsString(String id) {
        return Optional.ofNullable(games.get(id));
    }

    @Override
    public Map<String, Game> findAll() {
        return games.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, game -> deserializer.deserialize(game.getValue())));
    }

    @Override
    public Map<String, String> findAllAsString() {
        return Map.copyOf(games);
    }

    @Override
    public boolean add(String id, Game game) {
        return games.putIfAbsent(id, serializer.serialize(game)) == null;
    }

    @Override
    public void update(String id, Game game) {
        games.put(id, serializer.serialize(game));
    }

    @Override
    public Optional<Game> remove(String id) {
        return Optional.ofNullable(games.remove(id)).map(deserializer::deserialize);
    }
}
