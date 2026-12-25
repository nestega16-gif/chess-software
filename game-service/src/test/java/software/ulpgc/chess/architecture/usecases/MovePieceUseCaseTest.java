package software.ulpgc.chess.architecture.usecases;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.Infrastructure.adapters.PgnGameSerializer;
import software.ulpgc.chess.Infrastructure.persistence.InMemoryGameRepository;
import software.ulpgc.chess.architecture.domain.MoveExecutor;
import software.ulpgc.chess.architecture.model.Color;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.PlayedMove;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.chess.architecture.fixtures.Moves.move;
import static software.ulpgc.chess.architecture.fixtures.PositionBuilder.position;

@DisplayName("MovePieceUseCase")
class MovePieceUseCaseTest {

    private record Input(String gameId, PlayedMove playedMove, Color color) implements MovePieceUseCase.Input {}

    private final InMemoryGameRepository repository = new InMemoryGameRepository(new PgnGameSerializer());
    private final MovePieceUseCase movePiece = new MovePieceUseCase(repository);

    private MovePieceResult play(String gameId, String from, String to, Color color) {
        return movePiece.execute(new Input(gameId, new PlayedMove(move(from, to), Optional.empty()), color));
    }

    @Test
    @DisplayName("aplica la jugada y guarda la partida")
    void plays_and_saves() {
        repository.add("match-1", Game.initialGame());

        MovePieceResult result = play("match-1", "e2", "e4", Color.White);

        Game saved = repository.find("match-1").orElseThrow();
        assertEquals(new MovePieceResult.Played(saved), result);
        assertEquals(1, saved.moves().size());
    }

    @Test
    @DisplayName("la partida no existe")
    void game_not_found() {
        assertEquals(new MovePieceResult.GameNotFound(), play("missing", "e2", "e4", Color.White));
    }

    @Test
    @DisplayName("es ilegal si quien mueve no tiene el turno, aunque la pieza sea del color que juega, y no guarda nada")
    void not_your_turn() {
        repository.add("match-1", Game.initialGame());

        assertEquals(new MovePieceResult.IllegalMove(), play("match-1", "e2", "e4", Color.Black));
        assertEquals(Optional.of(Game.initialGame()), repository.find("match-1"));
    }

    @Test
    @DisplayName("jugada ilegal y no guarda nada")
    void illegal_move() {
        repository.add("match-1", Game.initialGame());

        assertEquals(new MovePieceResult.IllegalMove(), play("match-1", "e2", "e5", Color.White));
        assertEquals(Optional.of(Game.initialGame()), repository.find("match-1"));
    }

    @Test
    @DisplayName("el jaque mate devuelve GameFinished y guarda la jugada final en activas")
    void checkmate_finishes_game() {
        repository.add("match-1", playAll("f2f3", "e7e5", "g2g4"));

        MovePieceResult result = play("match-1", "d8", "h4", Color.Black);

        assertInstanceOf(MovePieceResult.GameFinished.class, result);
        assertEquals(MovePieceResult.Ending.CHECKMATE, ((MovePieceResult.GameFinished) result).ending());
        assertEquals(Optional.of(((MovePieceResult.GameFinished) result).game()), repository.find("match-1"));
    }

    @Test
    @DisplayName("el ahogado devuelve GameFinished y guarda la jugada final en activas")
    void stalemate_finishes_game() {
        repository.add("match-1", new Game(List.of(), position().with("h8", "k").with("g5", "Q").with("f7", "K").build()));

        MovePieceResult result = play("match-1", "g5", "g6", Color.White);

        assertInstanceOf(MovePieceResult.GameFinished.class, result);
        assertEquals(MovePieceResult.Ending.STALEMATE, ((MovePieceResult.GameFinished) result).ending());
        assertEquals(Optional.of(((MovePieceResult.GameFinished) result).game()), repository.find("match-1"));
    }

    @Test
    @DisplayName("la triple repetición devuelve GameFinished")
    void threefold_repetition_finishes_game() {
        repository.add("match-1", playAll("g1f3", "g8f6", "f3g1", "f6g8", "g1f3", "g8f6", "f3g1"));

        assertEnding(MovePieceResult.Ending.THREEFOLD_REPETITION, play("match-1", "f6", "g8", Color.Black));
    }

    @Test
    @DisplayName("la jugada 50 sin capturas ni peones devuelve GameFinished")
    void fifty_move_rule_finishes_game() {
        repository.add("match-1", new Game(List.of(), position().with("e1", "K").with("e8", "k").with("a1", "R").clocks(99, 80).build()));

        assertEnding(MovePieceResult.Ending.FIFTY_MOVE_RULE, play("match-1", "a1", "b1", Color.White));
    }

    @Test
    @DisplayName("capturar la última pieza deja material insuficiente y devuelve GameFinished")
    void insufficient_material_finishes_game() {
        repository.add("match-1", new Game(List.of(), position().with("e1", "K").with("e8", "k").with("e2", "r").build()));

        assertEnding(MovePieceResult.Ending.INSUFFICIENT_MATERIAL, play("match-1", "e1", "e2", Color.White));
    }

    @Test
    @DisplayName("el mate prevalece sobre la regla de los 50 movimientos")
    void checkmate_prevails_over_fifty_move_rule() {
        repository.add("match-1", new Game(List.of(), position()
                .with("g8", "k").with("f7", "p").with("g7", "p").with("h7", "p").with("a1", "R").with("e1", "K").clocks(99, 80).build()));

        assertEnding(MovePieceResult.Ending.CHECKMATE, play("match-1", "a1", "a8", Color.White));
    }

    private void assertEnding(MovePieceResult.Ending expected, MovePieceResult result) {
        assertInstanceOf(MovePieceResult.GameFinished.class, result);
        assertEquals(expected, ((MovePieceResult.GameFinished) result).ending());
    }

    private static Game playAll(String... moves) {
        Game game = Game.initialGame();
        for (String m : moves)
            game = new MoveExecutor(game).execute(new PlayedMove(move(m.substring(0, 2), m.substring(2, 4)), Optional.empty()));
        return game;
    }
}
