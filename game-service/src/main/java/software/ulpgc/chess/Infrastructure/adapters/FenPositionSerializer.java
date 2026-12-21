package software.ulpgc.chess.Infrastructure.adapters;

import software.ulpgc.chess.architecture.model.Position;

public class FenPositionSerializer implements PositionSerializer {
    private final FenBoardSerializer boardSerializer = new FenBoardSerializer();
    private final FenStateSerializer stateSerializer = new FenStateSerializer();

    @Override
    public String serialize(Position position) {
        return String.format("%s %s",
                boardSerializer.serialize(position.board()),
                stateSerializer.serialize(position.state())
        );
    }
}
