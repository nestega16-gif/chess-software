package software.ulpgc.chess.infrastructure.adapters;

import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Visibility;
import software.ulpgc.chess.architecture.usecases.CreateRoomUseCase;

import java.time.Duration;

public class JsonRoomDeserializer implements RoomDeserializer {
    private final JsonBodyParser parser = new JsonBodyParser();

    private record RoomBody(String player, Integer minutes, String visibility) {}

    private record Request(Player player, Duration matchDuration, Visibility visibility) implements CreateRoomUseCase.Input {}

    @Override
    public CreateRoomUseCase.Input deserialize(String body) {
        return toRequest(parser.parse(body, RoomBody.class));
    }

    private Request toRequest(RoomBody body) {
        return new Request(playerOf(body), durationOf(body.minutes()), visibilityOf(body.visibility()));
    }

    private Player playerOf(RoomBody body) {
        return new Player(parser.required(body.player(), "player"));
    }

    private Duration durationOf(Integer minutes) {
        if (minutes == null || minutes <= 0) throw new IllegalArgumentException("invalid minutes: " + minutes);
        return Duration.ofMinutes(minutes);
    }

    private Visibility visibilityOf(String visibility) {
        return switch (parser.required(visibility, "visibility")) {
            case "public" -> Visibility.PUBLIC;
            case "private" -> Visibility.PRIVATE;
            default -> throw new IllegalArgumentException("invalid visibility: " + visibility);
        };
    }
}
