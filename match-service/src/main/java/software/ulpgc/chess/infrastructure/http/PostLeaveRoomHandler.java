package software.ulpgc.chess.infrastructure.http;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.infrastructure.adapters.PlayerDeserializer;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.usecases.LeaveRoomUseCase;

public class PostLeaveRoomHandler implements Handler {
    private final LeaveRoomUseCase leaveRoom;
    private final PlayerDeserializer deserializer;

    private record Request(String roomId, Player player) implements LeaveRoomUseCase.Input {}

    public PostLeaveRoomHandler(LeaveRoomUseCase leaveRoom, PlayerDeserializer deserializer) {
        this.leaveRoom = leaveRoom;
        this.deserializer = deserializer;
    }

    @Override
    public void handle(Context context) {
        respond(context, leaveRoom.execute(requestOf(context)));
    }

    private Request requestOf(Context context) {
        return new Request(context.pathParam("id"), deserializer.deserialize(context.body()));
    }

    private void respond(Context context, LeaveRoomUseCase.Output output) {
        switch (output) {
            case SUCCESS -> context.status(204);
            case ROOM_NOT_FOUND -> context.status(404).result("room not found");
            case NOT_THE_HOST -> context.status(403).result("only the host can leave the room");
        }
    }
}
