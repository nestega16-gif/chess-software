package software.ulpgc.chess.Infraestructure.adapters;

import software.ulpgc.chess.architecture.domain.game.GameStatus;
import software.ulpgc.chess.architecture.domain.game.Position;
import software.ulpgc.chess.architecture.domain.model.Board;
import software.ulpgc.chess.architecture.ports.PositionDeserializer;

public class FenPositionDeserializer implements PositionDeserializer {

    @Override
    public Position deserialize(String position) {
        String[] positionParts = position.split(" ", 2);
        String board = positionParts[0]; String gameStatus = positionParts[1];
        return new Position(deserializeBoard(board), deserializeGamestatus(gameStatus));
    }

    private Board deserializeBoard(String board) {
        FenBoardDeserializer fenBoardDeserializer = new FenBoardDeserializer();
        return fenBoardDeserializer.deserialize(board);
    }

    private GameStatus deserializeGamestatus(String gameStatus) {
        FenGameStatusDeserializer fenGameStatusDeserializer = new FenGameStatusDeserializer();
        return fenGameStatusDeserializer.deserialize(gameStatus);
    }

}
