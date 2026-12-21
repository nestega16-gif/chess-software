package software.ulpgc.chess.Infrastructure.http;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.Infrastructure.adapters.GameSerializer;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.usecases.ShowAllGamesUseCase;

import java.util.Map;
import java.util.stream.Collectors;


public class GetAllGamesHandler implements Handler {
    private final ShowAllGamesUseCase showAllGames;
    private final GameSerializer serializer;

    public GetAllGamesHandler(ShowAllGamesUseCase showAllGames, GameSerializer serializer) {
        this.showAllGames = showAllGames;
        this.serializer = serializer;
    }

    @Override
    public void handle(Context context) {
        context.result(serialize(showAllGames.execute(null)));
    }

    private String serialize(Map<String, Game> games) {
        return games.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(game -> game.getKey() + "\t" + serializer.serialize(game.getValue()))
                .collect(Collectors.joining("\n"));
    }
}
