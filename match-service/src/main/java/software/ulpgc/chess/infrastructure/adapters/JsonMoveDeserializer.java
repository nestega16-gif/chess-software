package software.ulpgc.chess.infrastructure.adapters;

import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.usecases.MovePieceUseCase;

public class JsonMoveDeserializer implements MoveDeserializer {
    private final JsonBodyParser parser = new JsonBodyParser();

    private record MoveBody(String player, String move) {}

    private record Request(String matchId, Player player, String move) implements MovePieceUseCase.Input {}

    @Override
    public MovePieceUseCase.Input deserialize(String matchId, String body) {
        return toRequest(matchId, parser.parse(body, MoveBody.class));
    }

    private Request toRequest(String matchId, MoveBody body) {
        return new Request(matchId, playerOf(body), parser.required(body.move(), "move"));
    }

    private Player playerOf(MoveBody body) {
        return new Player(parser.required(body.player(), "player"));
    }
}
