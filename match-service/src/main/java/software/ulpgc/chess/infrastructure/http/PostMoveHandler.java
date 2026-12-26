package software.ulpgc.chess.infrastructure.http;

import io.javalin.http.ContentType;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.infrastructure.adapters.MatchSerializer;
import software.ulpgc.chess.infrastructure.adapters.MoveDeserializer;
import software.ulpgc.chess.architecture.usecases.MovePieceUseCase;

public class PostMoveHandler implements Handler {
    private final MovePieceUseCase movePiece;
    private final MoveDeserializer deserializer;
    private final MatchSerializer serializer;

    public PostMoveHandler(MovePieceUseCase movePiece, MoveDeserializer deserializer, MatchSerializer serializer) {
        this.movePiece = movePiece;
        this.deserializer = deserializer;
        this.serializer = serializer;
    }

    @Override
    public void handle(Context context) {
        respond(context, movePiece.execute(deserializer.deserialize(context.pathParam("id"), context.body())));
    }

    private void respond(Context context, MovePieceUseCase.Output output) {
        switch (output) {
            case MovePieceUseCase.Output.Played played -> context.contentType(ContentType.APPLICATION_JSON).result(serializer.serialize(played.match()));
            case MovePieceUseCase.Output.MatchNotFound notFound -> context.status(404).result("match not found");
            case MovePieceUseCase.Output.NotAPlayer notAPlayer -> context.status(403).result("not a player of this match");
            case MovePieceUseCase.Output.AlreadyFinished finished -> context.status(409).result("match already finished");
            case MovePieceUseCase.Output.OutOfTime outOfTime -> context.status(409).result("out of time");
            case MovePieceUseCase.Output.IllegalMove illegalMove -> context.status(422).result("illegal move");
        }
    }
}
