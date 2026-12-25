package software.ulpgc.chess.architecture.model;

import java.time.Duration;

public record Room(String id, Player player, Duration duration) {
}
