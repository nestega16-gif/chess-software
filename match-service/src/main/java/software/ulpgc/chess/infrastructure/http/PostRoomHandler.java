package software.ulpgc.chess.infrastructure.http;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.infrastructure.adapters.RoomDeserializer;
import software.ulpgc.chess.architecture.usecases.CreateRoomUseCase;

public class PostRoomHandler implements Handler {
    private final CreateRoomUseCase createRoom;
    private final RoomDeserializer deserializer;

    public PostRoomHandler(CreateRoomUseCase createRoom, RoomDeserializer deserializer) {
        this.createRoom = createRoom;
        this.deserializer = deserializer;
    }

    @Override
    public void handle(Context context) {
        context.status(201).result(createRoom.execute(deserializer.deserialize(context.body())));
    }
}
