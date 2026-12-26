package software.ulpgc.chess.infrastructure.persistence;

import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.ports.MatchRepository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryMatchRepository implements MatchRepository {
    private final Map<String, Match> matches = new ConcurrentHashMap<>();

    @Override
    public void add(Match match) {
        matches.put(match.id(), match);
    }

    @Override
    public void update(Match match) {
        matches.put(match.id(), match);
    }

    @Override
    public Optional<Match> find(String id) {
        return Optional.ofNullable(matches.get(id));
    }

    @Override
    public void remove(String id) {
        matches.remove(id);
    }
}
