package software.ulpgc.chess.infrastructure.http;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.architecture.usecases.ClaimTimeoutUseCase;

public class PostTimeoutHandler implements Handler {
    private final ClaimTimeoutUseCase claimTimeout;
    private final MatchActionResponder responder = new MatchActionResponder();

    public PostTimeoutHandler(ClaimTimeoutUseCase claimTimeout) {
        this.claimTimeout = claimTimeout;
    }

    @Override
    public void handle(Context context) {
        responder.respond(context, claimTimeout.execute(context.pathParam("id")));
    }
}
