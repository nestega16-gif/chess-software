package software.ulpgc.chess.infrastructure.http;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.infrastructure.adapters.PlayerDeserializer;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.usecases.JoinRoomUseCase;

public class PostJoinRoomHandler implements Handler {
    private final JoinRoomUseCase joinRoom;
    private final PlayerDeserializer deserializer;

    private record Request(String roomId, Player guest) implements JoinRoomUseCase.Input {}

    public PostJoinRoomHandler(JoinRoomUseCase joinRoom, PlayerDeserializer deserializer) {
        this.joinRoom = joinRoom;
        this.deserializer = deserializer;
    }

    @Override
    public void handle(Context context) {
        respond(context, joinRoom.execute(requestOf(context)));
    }

    private Request requestOf(Context context) {
        return new Request(context.pathParam("id"), deserializer.deserialize(context.body()));
    }

    private void respond(Context context, JoinRoomUseCase.Output output) {
        switch (output) {
            case JoinRoomUseCase.Output.Joined joined -> context.result(joined.matchId());
            case JoinRoomUseCase.Output.RoomNotFound notFound -> context.status(404).result("room not found");
            case JoinRoomUseCase.Output.AlreadyHost alreadyHost -> context.status(409).result("the host cannot join their own room");
        }
    }
}
