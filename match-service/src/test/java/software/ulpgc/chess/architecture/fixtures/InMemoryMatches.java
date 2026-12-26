package software.ulpgc.chess.architecture.fixtures;

import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.ports.MatchRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Doble de MatchRepository para los tests: guarda las partidas en memoria y da ids previsibles (match-1, match-2...). */
public class InMemoryMatches implements MatchRepository {
    private final Map<String, Match> matches = new LinkedHashMap<>();
    private int lastId = 0;

    @Override
    public String giveUniqueId() { return "match-" + ++lastId; }

    @Override
    public void add(Match match) { matches.put(match.id(), match); }

    @Override
    public void update(Match match) { matches.put(match.id(), match); }

    @Override
    public Optional<Match> find(String id) { return Optional.ofNullable(matches.get(id)); }

    @Override
    public void remove(String id) { matches.remove(id); }

    public List<Match> all() { return List.copyOf(matches.values()); }
}
