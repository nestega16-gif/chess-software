package software.ulpgc.chess.infrastructure.adapters;

import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import software.ulpgc.chess.architecture.model.Color;
import software.ulpgc.chess.architecture.model.Termination;
import software.ulpgc.chess.architecture.ports.GameGateway.MoveResult;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("HttpGameGateway (contra un game-service falso)")
class HttpGameGatewayTest {

    private final List<String> requests = new ArrayList<>();
    private Javalin gameService;
    private HttpGameGateway gateway;
    private int status = 200;
    private String body = "";

    @BeforeEach
    void start() {
        gameService = Javalin.create(config -> config.routes.before(context -> {
            requests.add((context.method() + " " + context.path() + " " + context.body()).strip());
            context.status(status).result(body).skipRemainingHandlers();
        })).start(0);
        gateway = new HttpGameGateway("http://localhost:" + gameService.port());
    }

    @AfterEach
    void stop() {
        gameService.stop();
    }

    private void willAnswer(int status, String body) {
        this.status = status;
        this.body = body;
    }

    @Test
    @DisplayName("crea la partida con el id del match")
    void creates_game() {
        willAnswer(201, "");

        gateway.create("m1");

        assertEquals(List.of("PUT /games/m1"), requests);
    }

    @Test
    @DisplayName("si la partida ya la creó un intento anterior, sigue adelante")
    void game_already_created() {
        willAnswer(409, "game already exists");

        assertDoesNotThrow(() -> gateway.create("m1"));
    }

    @Test
    @DisplayName("envía la jugada con el color como lo espera game-service")
    void sends_move() {
        willAnswer(200, "active");

        assertEquals(new MoveResult.Played(), gateway.move("m1", "e7e8q", Color.Black));
        assertEquals(List.of("POST /games/m1/moves {\"move\":\"e7e8q\",\"color\":\"b\"}"), requests);
    }

    @ParameterizedTest
    @CsvSource({"checkmate,CHECKMATE", "stalemate,STALEMATE", "threefold_repetition,THREEFOLD_REPETITION", "fifty_move_rule,FIFTY_MOVE_RULE", "insufficient_material,INSUFFICIENT_MATERIAL"})
    @DisplayName("traduce los finales de partida")
    void endings(String answer, Termination termination) {
        willAnswer(200, answer);

        assertEquals(new MoveResult.Finished(termination), gateway.move("m1", "d8h4", Color.Black));
    }

    @ParameterizedTest
    @ValueSource(ints = {400, 422})
    @DisplayName("una jugada ilegal o mal escrita es IllegalMove")
    void illegal_move(int status) {
        willAnswer(status, "illegal move");

        assertEquals(new MoveResult.IllegalMove(), gateway.move("m1", "hola", Color.White));
    }

    @Test
    @DisplayName("cierra la partida")
    void finishes_game() {
        gateway.finish("m1");

        assertEquals(List.of("POST /games/m1/finish"), requests);
    }

    @Test
    @DisplayName("una respuesta inesperada lanza GameServiceException en las tres operaciones")
    void unexpected_answer() {
        willAnswer(500, "boom");

        assertThrows(GameServiceException.class, () -> gateway.create("m1"));
        assertThrows(GameServiceException.class, () -> gateway.move("m1", "e2e4", Color.White));
        assertThrows(GameServiceException.class, () -> gateway.finish("m1"));
    }

    @Test
    @DisplayName("si game-service está apagado lanza GameServiceException")
    void game_service_down() {
        gameService.stop();

        assertThrows(GameServiceException.class, () -> gateway.create("m1"));
    }
}
