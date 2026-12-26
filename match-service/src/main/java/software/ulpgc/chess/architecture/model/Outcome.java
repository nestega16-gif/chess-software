package software.ulpgc.chess.architecture.model;

import java.util.Optional;

public record Outcome(Termination termination, Optional<Color> winner) {
    public boolean isDraw() { return winner.isEmpty(); }

}
