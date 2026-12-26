package software.ulpgc.chess.infrastructure.http;

import io.javalin.http.ContentType;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.infrastructure.adapters.MatchSerializer;
import software.ulpgc.chess.architecture.usecases.ShowMatchUseCase;

public class GetMatchHandler implements Handler {
    private final ShowMatchUseCase showMatch;
    private final MatchSerializer serializer;

    public GetMatchHandler(ShowMatchUseCase showMatch, MatchSerializer serializer) {
        this.showMatch = showMatch;
        this.serializer = serializer;
    }

    @Override
    public void handle(Context context) {
        showMatch.execute(context.pathParam("id"))
                .map(serializer::serialize)
                .ifPresentOrElse(
                        serializedMatch -> context.contentType(ContentType.APPLICATION_JSON).result(serializedMatch),
                        () -> context.status(404).result("match not found"));
    }
}
