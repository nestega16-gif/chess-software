package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.Game;

public sealed interface MovePieceResult {
    record Played(Game game) implements MovePieceResult {}

    record GameFinished(Game game, Ending ending) implements MovePieceResult {}

    record GameNotFound() implements MovePieceResult {}

    record IllegalMove() implements MovePieceResult {}

    enum Ending { CHECKMATE, STALEMATE, THREEFOLD_REPETITION, FIFTY_MOVE_RULE, INSUFFICIENT_MATERIAL }
}
