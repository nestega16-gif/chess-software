package software.ulpgc.chess.Infrastructure.http;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.Infrastructure.adapters.FenPositionSerializer;
import software.ulpgc.chess.architecture.usecases.ShowPositionUseCase;

public class GetPositionHandler implements Handler {
    private final ShowPositionUseCase showPosition;
    private final FenPositionSerializer serializer;

    public GetPositionHandler(ShowPositionUseCase showPosition, FenPositionSerializer serializer) {
        this.showPosition = showPosition;
        this.serializer = serializer;
    }

    @Override
    public void handle(Context context) {
        showPosition.execute(context.pathParam("id"))
                .map(serializer::serialize)
                .ifPresentOrElse(context::result, () -> context.status(404).result("active game not found"));
    }
}
