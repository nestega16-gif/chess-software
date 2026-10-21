package software.ulpgc.chess.adapters;

import software.ulpgc.chess.domain.game.GameStatus;
import software.ulpgc.chess.domain.game.Position;
import software.ulpgc.chess.domain.model.Board;
import software.ulpgc.chess.ports.PositionDeserializer;

public class FenPositionDeserializer implements PositionDeserializer {

    @Override
    public Position deserialize(String position) {
        FenBoardDeserializer fenBoardDeserializer = new FenBoardDeserializer();
        Board board = fenBoardDeserializer.deserialize(position.split(" ")[0]);
        FenGameStatusDeserializer fenGameStatusDeserializer = new FenGameStatusDeserializer();
        GameStatus gameStatus = fenGameStatusDeserializer.deserialize(position.split(" ",2)[1]);
        return new Position(board, gameStatus);
    }

}
