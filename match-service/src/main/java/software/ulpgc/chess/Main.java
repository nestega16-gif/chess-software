package software.ulpgc.chess;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import software.ulpgc.chess.infrastructure.adapters.GameServiceException;
import software.ulpgc.chess.infrastructure.adapters.HttpGameGateway;
import software.ulpgc.chess.infrastructure.adapters.JsonMatchSerializer;
import software.ulpgc.chess.infrastructure.adapters.JsonMoveDeserializer;
import software.ulpgc.chess.infrastructure.adapters.JsonPlayerDeserializer;
import software.ulpgc.chess.infrastructure.adapters.JsonRoomDeserializer;
import software.ulpgc.chess.infrastructure.adapters.JsonRoomSerializer;
import software.ulpgc.chess.infrastructure.adapters.MatchSerializer;
import software.ulpgc.chess.infrastructure.adapters.PlayerDeserializer;
import software.ulpgc.chess.infrastructure.http.GetMatchHandler;
import software.ulpgc.chess.infrastructure.http.GetRoomsHandler;
import software.ulpgc.chess.infrastructure.http.PostJoinRoomHandler;
import software.ulpgc.chess.infrastructure.http.PostLeaveRoomHandler;
import software.ulpgc.chess.infrastructure.http.PostMatchActionHandler;
import software.ulpgc.chess.infrastructure.http.PostMoveHandler;
import software.ulpgc.chess.infrastructure.http.PostRoomHandler;
import software.ulpgc.chess.infrastructure.http.PostTimeoutHandler;
import software.ulpgc.chess.infrastructure.persistence.InMemoryMatchRepository;
import software.ulpgc.chess.infrastructure.persistence.InMemoryRoomRepository;
import software.ulpgc.chess.architecture.ports.GameGateway;
import software.ulpgc.chess.architecture.ports.MatchRepository;
import software.ulpgc.chess.architecture.ports.RoomRepository;
import software.ulpgc.chess.architecture.usecases.AcceptAgreementUseCase;
import software.ulpgc.chess.architecture.usecases.ClaimTimeoutUseCase;
import software.ulpgc.chess.architecture.usecases.CreateRoomUseCase;
import software.ulpgc.chess.architecture.usecases.DeclineAgreementUseCase;
import software.ulpgc.chess.architecture.usecases.JoinRoomUseCase;
import software.ulpgc.chess.architecture.usecases.LeaveRoomUseCase;
import software.ulpgc.chess.architecture.usecases.MovePieceUseCase;
import software.ulpgc.chess.architecture.usecases.OfferAgreementUseCase;
import software.ulpgc.chess.architecture.usecases.ResignMatchUseCase;
import software.ulpgc.chess.architecture.usecases.ShowMatchUseCase;
import software.ulpgc.chess.architecture.usecases.ShowOpenRoomsUseCase;

public class Main {
    static void main() {
        RoomRepository roomRepository = giveInitialRoomRepository();
        MatchRepository matchRepository = giveInitialMatchRepository();
        GameGateway gameGateway = giveInitialGameGateway();
        Javalin.create(config -> init(config, roomRepository, matchRepository, gameGateway))
                .start(8081);
    }

    private static RoomRepository giveInitialRoomRepository() {
        return new InMemoryRoomRepository();
    }

    private static MatchRepository giveInitialMatchRepository() {
        return new InMemoryMatchRepository();
    }

    private static GameGateway giveInitialGameGateway() {
        return new HttpGameGateway(System.getenv().getOrDefault("GAME_SERVICE_URL", "http://localhost:8080"));
    }

    static void init(JavalinConfig config, RoomRepository roomRepository, MatchRepository matchRepository, GameGateway gameGateway) {
        initRooms(config, roomRepository, matchRepository, gameGateway);
        initMatches(config, matchRepository, gameGateway);
        config.routes.exception(IllegalArgumentException.class, (exception, context) -> context.status(400).result(exception.getMessage()));
        config.routes.exception(GameServiceException.class, (exception, context) -> context.status(502).result(exception.getMessage()));
    }

    private static void initRooms(JavalinConfig config, RoomRepository roomRepository, MatchRepository matchRepository, GameGateway gameGateway) {
        config.routes.post("/rooms", new PostRoomHandler(new CreateRoomUseCase(roomRepository), new JsonRoomDeserializer()));
        config.routes.get("/rooms", new GetRoomsHandler(new ShowOpenRoomsUseCase(roomRepository), new JsonRoomSerializer()));
        config.routes.post("/rooms/{id}/join", new PostJoinRoomHandler(new JoinRoomUseCase(roomRepository, matchRepository, gameGateway), new JsonPlayerDeserializer()));
        config.routes.post("/rooms/{id}/leave", new PostLeaveRoomHandler(new LeaveRoomUseCase(roomRepository), new JsonPlayerDeserializer()));
    }

    private static void initMatches(JavalinConfig config, MatchRepository repository, GameGateway gameGateway) {
        PlayerDeserializer deserializer = new JsonPlayerDeserializer();
        MatchSerializer serializer = new JsonMatchSerializer();
        config.routes.get("/matches/{id}", new GetMatchHandler(new ShowMatchUseCase(repository), serializer));
        config.routes.post("/matches/{id}/moves", new PostMoveHandler(new MovePieceUseCase(repository, gameGateway), new JsonMoveDeserializer(), serializer));
        config.routes.post("/matches/{id}/resign", new PostMatchActionHandler(new ResignMatchUseCase(repository, gameGateway), deserializer));
        config.routes.post("/matches/{id}/agreement/offer", new PostMatchActionHandler(new OfferAgreementUseCase(repository), deserializer));
        config.routes.post("/matches/{id}/agreement/accept", new PostMatchActionHandler(new AcceptAgreementUseCase(repository, gameGateway), deserializer));
        config.routes.post("/matches/{id}/agreement/decline", new PostMatchActionHandler(new DeclineAgreementUseCase(repository), deserializer));
        config.routes.post("/matches/{id}/timeout", new PostTimeoutHandler(new ClaimTimeoutUseCase(repository, gameGateway)));
    }
}
