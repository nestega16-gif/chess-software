package software.ulpgc.chess.Infrastructure.http;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.Infrastructure.adapters.GameSerializer;
import software.ulpgc.chess.architecture.usecases.ShowGameUseCase;

public class GetGameHandler implements Handler {
    private final ShowGameUseCase showGame;
    private final GameSerializer serializer;

    public GetGameHandler(ShowGameUseCase showGame, GameSerializer serializer) {
        this.showGame = showGame;
        this.serializer = serializer;
    }

    @Override
    public void handle(Context context) {
        showGame.execute(context.pathParam("id"))
                .map(serializer::serialize)
                .ifPresentOrElse(context::result, () -> context.status(404).result("game not found"));
    }
}
