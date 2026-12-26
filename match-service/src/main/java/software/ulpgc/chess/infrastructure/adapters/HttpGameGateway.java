package software.ulpgc.chess.infrastructure.adapters;

import com.google.gson.Gson;
import software.ulpgc.chess.architecture.model.Color;
import software.ulpgc.chess.architecture.model.Termination;
import software.ulpgc.chess.architecture.ports.GameGateway;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Locale;

public class HttpGameGateway implements GameGateway {
    private static final Duration TIMEOUT = Duration.ofSeconds(5);

    private final HttpClient client = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
    private final Gson gson = new Gson();
    private final String gameServiceUrl;

    public HttpGameGateway(String gameServiceUrl) {
        this.gameServiceUrl = gameServiceUrl;
    }

    private record MoveBody(String move, char color) {}

    @Override
    public void create(String matchId) {
        HttpResponse<String> response = send(request(matchId, "").PUT(BodyPublishers.noBody()));
        if (!isCreated(response) && !wasAlreadyCreated(response)) throw unexpected(response);
    }

    @Override
    public MoveResult move(String matchId, String move, Color color) {
        HttpResponse<String> response = send(request(matchId, "/moves").POST(json(new MoveBody(move, color.getSymbol()))));
        return switch (response.statusCode()) {
            case 200 -> resultOf(response.body());
            case 400, 422 -> new MoveResult.IllegalMove();
            default -> throw unexpected(response);
        };
    }

    @Override
    public void finish(String matchId) {
        HttpResponse<String> response = send(request(matchId, "/finish").POST(BodyPublishers.noBody()));
        if (response.statusCode() != 200) throw unexpected(response);
    }

    private boolean isCreated(HttpResponse<String> response) {
        return response.statusCode() == 201;
    }

    private boolean wasAlreadyCreated(HttpResponse<String> response) {
        return response.statusCode() == 409;
    }

    private MoveResult resultOf(String status) {
        return status.equals("active") ? new MoveResult.Played() : new MoveResult.Finished(terminationOf(status));
    }

    private Termination terminationOf(String status) {
        return Termination.valueOf(status.toUpperCase(Locale.ROOT));
    }

    private HttpRequest.Builder request(String matchId, String action) {
        return HttpRequest.newBuilder(URI.create(gameServiceUrl + "/games/" + matchId + action)).timeout(TIMEOUT);
    }

    private HttpRequest.BodyPublisher json(MoveBody body) {
        return BodyPublishers.ofString(gson.toJson(body), StandardCharsets.UTF_8);
    }

    private HttpResponse<String> send(HttpRequest.Builder request) {
        try {
            return client.send(request.build(), BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new GameServiceException("game-service is not responding", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new GameServiceException("interrupted while waiting for game-service", e);
        }
    }

    private GameServiceException unexpected(HttpResponse<String> response) {
        return new GameServiceException("game-service answered " + response.statusCode() + ": " + response.body());
    }
}
