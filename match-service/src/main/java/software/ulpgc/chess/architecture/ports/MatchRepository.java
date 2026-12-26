package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.Match;

import java.util.Optional;

public interface MatchRepository {
    String giveUniqueId();
    void add(Match match);
    void update(Match match);
    Optional<Match> find(String id);
    void remove(String id);
}
