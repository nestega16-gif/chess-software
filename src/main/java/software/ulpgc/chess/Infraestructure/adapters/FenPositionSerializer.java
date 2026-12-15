package software.ulpgc.chess.Infraestructure.adapters;

import software.ulpgc.chess.architecture.model.Position;

public class FenPositionSerializer implements PositionSerializer {
    @Override
    public String serialize(Position position) {
        FenBoardSerializer fenBoardSerializer = new FenBoardSerializer();
        FenGameStatusSerializer fenGameStatusSerializer = new FenGameStatusSerializer();
        return String.format("%s %s",
                fenBoardSerializer.serialize(position.board()),
                fenGameStatusSerializer.serialize(position.gameStatus())
        );
    }
}
