package software.ulpgc.chess.infrastructure.adapters;

import software.ulpgc.chess.architecture.model.Player;

public class JsonPlayerDeserializer implements PlayerDeserializer {
    private final JsonBodyParser parser = new JsonBodyParser();

    private record PlayerBody(String player) {}

    @Override
    public Player deserialize(String body) {
        return playerOf(parser.parse(body, PlayerBody.class));
    }

    private Player playerOf(PlayerBody body) {
        return new Player(parser.required(body.player(), "player"));
    }
}
