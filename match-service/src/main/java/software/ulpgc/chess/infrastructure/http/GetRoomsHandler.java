package software.ulpgc.chess.infrastructure.http;

import io.javalin.http.ContentType;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.infrastructure.adapters.RoomSerializer;
import software.ulpgc.chess.architecture.usecases.ShowOpenRoomsUseCase;

public class GetRoomsHandler implements Handler {
    private final ShowOpenRoomsUseCase showOpenRooms;
    private final RoomSerializer serializer;

    public GetRoomsHandler(ShowOpenRoomsUseCase showOpenRooms, RoomSerializer serializer) {
        this.showOpenRooms = showOpenRooms;
        this.serializer = serializer;
    }

    @Override
    public void handle(Context context) {
        context.contentType(ContentType.APPLICATION_JSON).result(serializer.serialize(showOpenRooms.execute(null)));
    }
}
