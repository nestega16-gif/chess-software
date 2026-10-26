package software.ulpgc.chess.adapters;

import software.ulpgc.chess.domain.game.Position;
import software.ulpgc.chess.ports.PositionSerializer;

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
