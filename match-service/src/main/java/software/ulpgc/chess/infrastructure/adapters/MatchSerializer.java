package software.ulpgc.chess.infrastructure.adapters;

import software.ulpgc.chess.architecture.model.Match;

public interface MatchSerializer {
    String serialize(Match match);
}
