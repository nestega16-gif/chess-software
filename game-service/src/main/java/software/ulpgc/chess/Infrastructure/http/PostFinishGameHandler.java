package software.ulpgc.chess.Infrastructure.http;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.Infrastructure.adapters.GameSerializer;
import software.ulpgc.chess.architecture.usecases.FinishGameUseCase;
import software.ulpgc.chess.architecture.usecases.ShowGameUseCase;

public class PostFinishGameHandler implements Handler {
    private final FinishGameUseCase finishGame;
    private final ShowGameUseCase showGame;
    private final GameSerializer serializer;

    public PostFinishGameHandler(FinishGameUseCase finishGame, ShowGameUseCase showGame, GameSerializer serializer) {
        this.finishGame = finishGame;
        this.showGame = showGame;
        this.serializer = serializer;
    }


    @Override
    public void handle(Context context) {
        finishGame.execute(context.pathParam("id"))
                .or(() -> showGame.execute(context.pathParam("id")))
                .map(serializer::serialize)
                .ifPresentOrElse(context::result, () -> context.status(404).result("game not found"));
    }
}
