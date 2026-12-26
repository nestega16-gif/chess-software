package software.ulpgc.chess;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import software.ulpgc.chess.architecture.ports.GameGateway;
import software.ulpgc.chess.architecture.ports.MatchRepository;
import software.ulpgc.chess.architecture.ports.RoomRepository;
import software.ulpgc.chess.architecture.usecases.MovePieceUseCase;

public class Main {
    static void main() {
        RoomRepository roomRepository = giveInitialRoomRepository();
        MatchRepository matchRepository = giveInitialMatchRepository();
        GameGateway gameGateway = giveInitialGameGatewayRepository();
        Javalin.create(config -> init(config, roomRepository, matchRepository, gameGateway))
                .start(8080);
    }

    private static RoomRepository giveInitialRoomRepository() {
        return null;
    }

    private static MatchRepository giveInitialMatchRepository() {
        return null;
    }

    private static GameGateway giveInitialGameGatewayRepository() {
        return null;
    }

    private static void init(JavalinConfig config, RoomRepository roomRepository, MatchRepository matchRepository, GameGateway) {

    }

}
