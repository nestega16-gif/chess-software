package software.ulpgc.chess.Infraestructure.adapters;

import software.ulpgc.chess.architecture.model.Board;

public interface BoardSerializer {
    String serialize(Board board);
}
