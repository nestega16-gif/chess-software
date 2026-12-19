package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.Game;

public sealed interface MovePieceResult {
    record Played(Game game) implements MovePieceResult {}

    record GameNotFound() implements MovePieceResult {}

    record NotYourTurn() implements MovePieceResult {}

    record IllegalMove() implements MovePieceResult {}
}
