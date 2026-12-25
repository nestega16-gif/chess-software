package software.ulpgc.chess;

import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.Infrastructure.adapters.PgnGameSerializer;
import software.ulpgc.chess.Infrastructure.persistence.InMemoryGameRepository;
import software.ulpgc.chess.Infrastructure.persistence.InMemoryFinishedGameRepository;
import software.ulpgc.chess.Infrastructure.adapters.PgnGameDeserializer;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("API HTTP de game-service (extremo a extremo)")
class GameApiTest {

    private final HttpClient client = HttpClient.newHttpClient();
    private Javalin app;

    @BeforeEach
    void start() {
        app = Javalin.create(config -> Main.init(config,
                new InMemoryGameRepository(new PgnGameSerializer()),
                new InMemoryFinishedGameRepository(new PgnGameSerializer(), new PgnGameDeserializer()),
                new PgnGameSerializer())).start(0);
    }

    @AfterEach
    void stop() {
        app.stop();
    }

    @Test
    @DisplayName("PUT crea la partida una sola vez")
    void create_game() throws Exception {
        assertEquals(201, put("/games/g1").statusCode());
        assertEquals(409, put("/games/g1").statusCode());
    }

    @Test
    @DisplayName("una jugada legal actualiza la partida y la posición")
    void legal_move() throws Exception {
        put("/games/g1");
        assertResponse(200, "active", move("g1", "e2e4", "w"));
        assertResponse(200, "1.e4", get("/games/g1"));
        assertResponse(200, "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1", get("/games/g1/position"));
    }

    @Test
    @DisplayName("jugada ilegal o fuera de turno da 422, partida inexistente 404 y cuerpo mal formado 400")
    void errors() throws Exception {
        put("/games/g1");
        assertEquals(422, move("g1", "e2e5", "w").statusCode());
        assertEquals(422, move("g1", "e7e5", "b").statusCode());
        assertEquals(404, move("nope", "e2e4", "w").statusCode());
        assertEquals(400, post("/games/g1/moves", "{\"move\":\"e2e4\",\"color\":\"white\"}").statusCode());
        assertEquals(404, get("/games/nope").statusCode());
        assertEquals(404, get("/games/nope/position").statusCode());
        assertEquals(404, post("/games/nope/finish", "").statusCode());
    }

    @Test
    @DisplayName("el jaque mate archiva la partida y finish es idempotente")
    void checkmate_archives_game() throws Exception {
        put("/games/g1");
        move("g1", "f2f3", "w");
        move("g1", "e7e5", "b");
        move("g1", "g2g4", "w");
        assertResponse(200, "checkmate", move("g1", "d8h4", "b"));
        assertEquals(404, get("/games/g1/position").statusCode());
        assertResponse(200, "1.f3 e5 2.g4 Qh4#", get("/games/g1"));
        assertResponse(200, "1.f3 e5 2.g4 Qh4#", post("/games/g1/finish", ""));
        assertResponse(200, "1.f3 e5 2.g4 Qh4#", post("/games/g1/finish", ""));
    }

    @Test
    @DisplayName("la triple repetición archiva la partida")
    void threefold_repetition_archives_game() throws Exception {
        put("/games/g1");
        move("g1", "g1f3", "w");
        move("g1", "g8f6", "b");
        move("g1", "f3g1", "w");
        move("g1", "f6g8", "b");
        move("g1", "g1f3", "w");
        move("g1", "g8f6", "b");
        assertResponse(200, "active", move("g1", "f3g1", "w"));
        assertResponse(200, "threefold_repetition", move("g1", "f6g8", "b"));
        assertEquals(404, get("/games/g1/position").statusCode());
        assertResponse(200, "1.Nf3 Nf6 2.Ng1 Ng8 3.Nf3 Nf6 4.Ng1 Ng8", get("/games/g1"));
    }

    @Test
    @DisplayName("GET /games lista activas y terminadas, una por línea")
    void all_games() throws Exception {
        put("/games/a");
        put("/games/b");
        move("a", "e2e4", "w");
        post("/games/b/finish", "");
        assertResponse(200, "a\t1.e4\nb\t", get("/games"));
    }

    private void assertResponse(int status, String body, HttpResponse<String> response) {
        assertEquals(status, response.statusCode());
        assertEquals(body, response.body());
    }

    private HttpResponse<String> move(String id, String move, String color) throws IOException, InterruptedException {
        return post("/games/" + id + "/moves", "{\"move\":\"" + move + "\",\"color\":\"" + color + "\"}");
    }

    private HttpResponse<String> put(String path) throws IOException, InterruptedException {
        return send(request(path).PUT(HttpRequest.BodyPublishers.noBody()));
    }

    private HttpResponse<String> post(String path, String body) throws IOException, InterruptedException {
        return send(request(path).POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8)));
    }

    private HttpResponse<String> get(String path) throws IOException, InterruptedException {
        return send(request(path).GET());
    }

    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create("http://localhost:" + app.port() + path));
    }

    private HttpResponse<String> send(HttpRequest.Builder request) throws IOException, InterruptedException {
        return client.send(request.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }
}
