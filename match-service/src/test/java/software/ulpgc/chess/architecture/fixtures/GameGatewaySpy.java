package software.ulpgc.chess.architecture.fixtures;

import software.ulpgc.chess.architecture.model.Color;
import software.ulpgc.chess.architecture.ports.GameGateway;

import java.util.ArrayList;
import java.util.List;

/**
 * Doble de GameGateway para los tests: no llama a game-service.
 * Apunta qué partidas se crean o terminan y qué jugadas recibe, y responde a las jugadas lo que se le indique (por defecto, Played).
 */
public class GameGatewaySpy implements GameGateway {
    public record SentMove(String matchId, String move, Color color) {}

    private final List<String> createdGames = new ArrayList<>();
    private final List<String> finishedGames = new ArrayList<>();
    private final List<SentMove> sentMoves = new ArrayList<>();
    private MoveResult nextResult = new MoveResult.Played();

    @Override
    public void create(String matchId) { createdGames.add(matchId); }

    @Override
    public MoveResult move(String matchId, String move, Color color) {
        sentMoves.add(new SentMove(matchId, move, color));
        return nextResult;
    }

    @Override
    public void finish(String matchId) { finishedGames.add(matchId); }

    public void willAnswer(MoveResult result) { nextResult = result; }

    public List<String> createdGames() { return List.copyOf(createdGames); }

    public List<String> finishedGames() { return List.copyOf(finishedGames); }

    public List<SentMove> sentMoves() { return List.copyOf(sentMoves); }
}
