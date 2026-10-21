package software.ulpgc.chess.domain.game;


import software.ulpgc.chess.domain.model.Board;

public record Position(Board board, GameStatus gameStatus) {

}
