package software.ulpgc.chess.architecture.model;

import java.time.Duration;

public record Room(String id, Player host, Duration matchDuration, Visibility visibility) {
    public boolean isHostedBy(Player player) { return host.equals(player); }
}
