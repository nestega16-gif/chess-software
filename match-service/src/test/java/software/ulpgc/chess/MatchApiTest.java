package software.ulpgc.chess;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.infrastructure.adapters.HttpGameGateway;
import software.ulpgc.chess.infrastructure.persistence.InMemoryMatchRepository;
import software.ulpgc.chess.infrastructure.persistence.InMemoryRoomRepository;
import software.ulpgc.chess.architecture.fixtures.GameGatewaySpy;
import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.model.Termination;
import software.ulpgc.chess.architecture.ports.GameGateway;
import software.ulpgc.chess.architecture.ports.GameGateway.MoveResult;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("API HTTP de match-service (extremo a extremo, con game-service simulado)")
class MatchApiTest {

    private static final String ANA = "{\"player\":\"ana\"}";
    private static final String LUIS = "{\"player\":\"luis\"}";
    private static final String EVA = "{\"player\":\"eva\"}";

    private final HttpClient client = HttpClient.newHttpClient();
    private final InMemoryMatchRepository matches = new InMemoryMatchRepository();
    private final GameGatewaySpy games = new GameGatewaySpy();
    private Javalin app;

    @BeforeEach
    void start() {
        app = start(games);
    }

    private Javalin start(GameGateway gateway) {
        return Javalin.create(config -> Main.init(config, new InMemoryRoomRepository(), matches, gateway)).start(0);
    }

    @AfterEach
    void stop() {
        app.stop();
    }

    @Test
    @DisplayName("solo se listan las salas públicas")
    void lists_public_rooms() throws Exception {
        assertEquals("[]", get("/rooms").body());
        String id = createRoom("Néstor", "public");
        createRoom("luis", "private");

        assertResponse(200, "[{\"id\":\"" + id + "\",\"host\":\"Néstor\",\"minutes\":5}]", get("/rooms"));
    }

    @Test
    @DisplayName("al unirse empieza la partida, y el anfitrión la encuentra con el id de su sala")
    void join_room() throws Exception {
        String id = createRoom("ana", "private");
        assertEquals(404, get("/matches/" + id).statusCode());

        assertResponse(200, id, post("/rooms/" + id + "/join", LUIS));

        JsonObject match = match(id);
        assertEquals("ana", match.get("whitePlayer").getAsString());
        assertEquals("luis", match.get("blackPlayer").getAsString());
        assertEquals(300_000, match.getAsJsonObject("clock").get("whiteMillis").getAsLong());
        assertEquals("w", match.getAsJsonObject("clock").get("activeColor").getAsString());
        assertTrue(match.get("agreementOffer").isJsonNull());
        assertTrue(match.get("outcome").isJsonNull());
    }

    @Test
    @DisplayName("errores de las salas")
    void room_errors() throws Exception {
        String id = createRoom("ana", "public");

        assertEquals(409, post("/rooms/" + id + "/join", ANA).statusCode());
        assertEquals(404, post("/rooms/nope/join", LUIS).statusCode());
        assertEquals(403, post("/rooms/" + id + "/leave", LUIS).statusCode());
        assertEquals(204, post("/rooms/" + id + "/leave", ANA).statusCode());
        assertEquals(404, post("/rooms/" + id + "/leave", ANA).statusCode());
    }

    @Test
    @DisplayName("un cuerpo mal formado o incompleto da 400")
    void bad_requests() throws Exception {
        assertResponse(400, "empty body", post("/rooms", ""));
        assertResponse(400, "malformed JSON", post("/rooms", "{"));
        assertResponse(400, "missing player", post("/rooms", "{\"minutes\":5,\"visibility\":\"public\"}"));
        assertResponse(400, "invalid minutes: 0", post("/rooms", "{\"player\":\"ana\",\"minutes\":0,\"visibility\":\"public\"}"));
        assertResponse(400, "invalid visibility: hidden", post("/rooms", "{\"player\":\"ana\",\"minutes\":5,\"visibility\":\"hidden\"}"));
        assertResponse(400, "missing move", post("/matches/" + startMatch() + "/moves", ANA));
    }

    @Test
    @DisplayName("una jugada devuelve la partida con el turno cambiado")
    void move() throws Exception {
        HttpResponse<String> response = move(startMatch(), "ana", "e2e4");

        assertEquals(200, response.statusCode());
        assertEquals("b", json(response).getAsJsonObject("clock").get("activeColor").getAsString());
    }

    @Test
    @DisplayName("el jaque mate termina la partida")
    void checkmate() throws Exception {
        String id = startMatch();
        games.willAnswer(new MoveResult.Finished(Termination.CHECKMATE));

        assertOutcome("checkmate", "b", json(move(id, "luis", "d8h4")));
        assertResponse(409, "match already finished", move(id, "ana", "e2e4"));
    }

    @Test
    @DisplayName("errores al mover")
    void move_errors() throws Exception {
        String id = startMatch();
        games.willAnswer(new MoveResult.IllegalMove());

        assertEquals(422, move(id, "ana", "e2e5").statusCode());
        assertEquals(403, move(id, "eva", "e2e4").statusCode());
        assertEquals(404, move("nope", "ana", "e2e4").statusCode());
    }

    @Test
    @DisplayName("rendirse da la victoria al rival")
    void resign() throws Exception {
        String id = startMatch();

        assertEquals(403, post("/matches/" + id + "/resign", EVA).statusCode());
        assertEquals(204, post("/matches/" + id + "/resign", ANA).statusCode());
        assertOutcome("resignation", "b", match(id));
        assertEquals(409, post("/matches/" + id + "/resign", ANA).statusCode());
    }

    @Test
    @DisplayName("tablas: se ofrecen, se rechazan, se vuelven a ofrecer y se aceptan")
    void agreement() throws Exception {
        String agreement = "/matches/" + startMatch() + "/agreement";

        assertEquals(409, post(agreement + "/accept", LUIS).statusCode());
        assertEquals(204, post(agreement + "/offer", ANA).statusCode());
        assertEquals(409, post(agreement + "/offer", LUIS).statusCode());
        assertEquals(204, post(agreement + "/decline", LUIS).statusCode());
        assertEquals(204, post(agreement + "/offer", LUIS).statusCode());
        assertEquals("b", match(agreement.split("/")[2]).get("agreementOffer").getAsString());
        assertEquals(204, post(agreement + "/accept", ANA).statusCode());
        assertOutcome("agreement", null, match(agreement.split("/")[2]));
    }

    @Test
    @DisplayName("reclamar el tiempo solo termina la partida si se ha agotado de verdad")
    void timeout() throws Exception {
        matches.add(Match.initial("late", Instant.now().minusSeconds(301), new Player("ana"), new Player("luis"), Duration.ofMinutes(5)));

        assertEquals(409, post("/matches/" + startMatch() + "/timeout", "").statusCode());
        assertResponse(409, "out of time", move("late", "ana", "e2e4"));
        assertEquals(204, post("/matches/late/timeout", "").statusCode());
        assertOutcome("timeout", "b", match("late"));
        assertEquals(404, post("/matches/nope/timeout", "").statusCode());
    }

    @Test
    @DisplayName("si game-service está apagado responde 502, y la sala sigue abierta")
    void game_service_down() throws Exception {
        app.stop();
        app = start(new HttpGameGateway("http://localhost:1"));
        String id = createRoom("ana", "public");

        assertEquals(502, post("/rooms/" + id + "/join", LUIS).statusCode());
        assertTrue(get("/rooms").body().contains(id));
    }

    private String createRoom(String player, String visibility) throws IOException, InterruptedException {
        HttpResponse<String> response = post("/rooms", "{\"player\":\"" + player + "\",\"minutes\":5,\"visibility\":\"" + visibility + "\"}");
        assertEquals(201, response.statusCode());
        return response.body();
    }

    private String startMatch() throws IOException, InterruptedException {
        return post("/rooms/" + createRoom("ana", "public") + "/join", LUIS).body();
    }

    private HttpResponse<String> move(String id, String player, String move) throws IOException, InterruptedException {
        return post("/matches/" + id + "/moves", "{\"player\":\"" + player + "\",\"move\":\"" + move + "\"}");
    }

    private JsonObject match(String id) throws IOException, InterruptedException {
        return json(get("/matches/" + id));
    }

    private JsonObject json(HttpResponse<String> response) {
        return JsonParser.parseString(response.body()).getAsJsonObject();
    }

    private void assertOutcome(String termination, String winner, JsonObject match) {
        JsonObject outcome = match.getAsJsonObject("outcome");
        assertEquals(termination, outcome.get("termination").getAsString());
        assertEquals(winner, outcome.get("winner").isJsonNull() ? null : outcome.get("winner").getAsString());
    }

    private void assertResponse(int status, String body, HttpResponse<String> response) {
        assertEquals(status, response.statusCode());
        assertEquals(body, response.body());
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
