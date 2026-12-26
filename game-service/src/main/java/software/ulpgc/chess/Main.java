package software.ulpgc.chess;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import software.ulpgc.chess.Infrastructure.adapters.FenPositionSerializer;
import software.ulpgc.chess.Infrastructure.adapters.PgnGameDeserializer;
import software.ulpgc.chess.Infrastructure.adapters.PgnGameSerializer;
import software.ulpgc.chess.Infrastructure.adapters.JsonMoveDeserializer;
import software.ulpgc.chess.Infrastructure.http.GetAllGamesHandler;
import software.ulpgc.chess.Infrastructure.http.GetGameHandler;
import software.ulpgc.chess.Infrastructure.http.GetPositionHandler;
import software.ulpgc.chess.Infrastructure.http.PostFinishGameHandler;
import software.ulpgc.chess.Infrastructure.http.PostMoveHandler;
import software.ulpgc.chess.Infrastructure.http.PutGameHandler;
import software.ulpgc.chess.Infrastructure.persistence.InMemoryFinishedGameRepository;
import software.ulpgc.chess.Infrastructure.persistence.InMemoryGameRepository;
import software.ulpgc.chess.architecture.ports.GameRepository;
import software.ulpgc.chess.Infrastructure.adapters.GameSerializer;
import software.ulpgc.chess.architecture.usecases.CreateInitialGameUseCase;
import software.ulpgc.chess.architecture.usecases.FinishGameUseCase;
import software.ulpgc.chess.architecture.usecases.MovePieceUseCase;
import software.ulpgc.chess.architecture.usecases.ShowAllGamesUseCase;
import software.ulpgc.chess.architecture.usecases.ShowGameUseCase;
import software.ulpgc.chess.architecture.usecases.ShowPositionUseCase;

public class Main {
    static void main() {
        GameRepository activeGames = giveInitialActiveGameRepository();
        GameRepository finishedGames = giveInitialFinishedGameRepository();
        Javalin.create(config -> init(config, activeGames, finishedGames, new PgnGameSerializer()))
                .start(8080);
    }

    private static GameRepository giveInitialActiveGameRepository() {
        return new InMemoryGameRepository(new PgnGameSerializer());
    }

    private static GameRepository giveInitialFinishedGameRepository() {
        return new InMemoryFinishedGameRepository(new PgnGameSerializer(), new PgnGameDeserializer());
    }

    static void init(JavalinConfig config, GameRepository activeGames, GameRepository finishedGames, GameSerializer serializer) {
        FinishGameUseCase finishGame = new FinishGameUseCase(activeGames, finishedGames);
        ShowGameUseCase showGame = new ShowGameUseCase(activeGames, finishedGames);
        config.routes.put("/games/{id}", new PutGameHandler(new CreateInitialGameUseCase(activeGames, finishedGames)));
        config.routes.post("/games/{id}/moves", new PostMoveHandler(new MovePieceUseCase(activeGames), finishGame, new JsonMoveDeserializer()));
        config.routes.post("/games/{id}/finish", new PostFinishGameHandler(finishGame, showGame, serializer));
        config.routes.get("/games", new GetAllGamesHandler(new ShowAllGamesUseCase(activeGames, finishedGames), serializer));
        config.routes.get("/games/{id}", new GetGameHandler(showGame, serializer));
        config.routes.get("/games/{id}/position", new GetPositionHandler(new ShowPositionUseCase(activeGames), new FenPositionSerializer()));
        config.routes.exception(IllegalArgumentException.class, (exception, context) -> context.status(400).result(exception.getMessage()));
    }
}
