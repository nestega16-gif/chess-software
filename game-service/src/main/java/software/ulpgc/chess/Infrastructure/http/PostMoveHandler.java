package software.ulpgc.chess.Infrastructure.http;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.Infrastructure.adapters.MoveDeserializer;
import software.ulpgc.chess.architecture.usecases.FinishGameUseCase;
import software.ulpgc.chess.architecture.usecases.MovePieceResult;
import software.ulpgc.chess.architecture.usecases.MovePieceUseCase;

import java.util.Locale;

public class PostMoveHandler implements Handler {
    private final MovePieceUseCase movePiece;
    private final FinishGameUseCase finishGame;
    private final MoveDeserializer deserializer;

    public PostMoveHandler(MovePieceUseCase movePiece, FinishGameUseCase finishGame, MoveDeserializer deserializer) {
        this.movePiece = movePiece;
        this.finishGame = finishGame;
        this.deserializer = deserializer;
    }

    @Override
    public void handle(Context context) {
        respond(context, movePiece.execute(deserializer.deserialize(context.pathParam("id"), context.body())));
    }

    private void respond(Context context, MovePieceResult result) {
        switch (result) {
            case MovePieceResult.Played played -> context.result("active");
            case MovePieceResult.GameFinished finished -> finish(context, finished.ending());
            case MovePieceResult.GameNotFound notFound -> context.status(404).result("game not found");
            case MovePieceResult.IllegalMove illegalMove -> context.status(422).result("illegal move");
        }
    }

    private void finish(Context context, MovePieceResult.Ending ending) {
        finishGame.execute(context.pathParam("id"));
        context.result(ending.name().toLowerCase(Locale.ROOT));
    }
}
