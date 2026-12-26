package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.Color;
import software.ulpgc.chess.architecture.model.Termination;

public interface GameGateway {
    void create(String matchId);

    MoveResult move(String matchId, String move, Color color);

    void finish(String matchId);

    sealed interface MoveResult {
        record Played() implements MoveResult {}

        record Finished(Termination termination) implements MoveResult {}

        record IllegalMove() implements MoveResult {}
    }
}
