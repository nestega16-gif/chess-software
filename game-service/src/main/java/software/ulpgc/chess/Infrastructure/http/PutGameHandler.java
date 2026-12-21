package software.ulpgc.chess.Infrastructure.http;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.architecture.usecases.CreateInitialGameUseCase;

public class PutGameHandler implements Handler {
    private final CreateInitialGameUseCase createGame;

    public PutGameHandler(CreateInitialGameUseCase createGame) {
        this.createGame = createGame;
    }

    @Override
    public void handle(Context context) {
        createGame.execute(context.pathParam("id"))
                .ifPresentOrElse(game -> context.status(201), () -> context.status(409).result("game already exists"));
    }
}
