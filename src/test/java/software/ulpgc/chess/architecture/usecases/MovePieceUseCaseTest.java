package software.ulpgc.chess.architecture.usecases;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.Infrastructure.persistence.InMemoryActiveGameRepository;
import software.ulpgc.chess.architecture.model.Color;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.PlayedMove;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.chess.architecture.fixtures.Moves.move;

@DisplayName("MovePieceUseCase")
class MovePieceUseCaseTest {

    private record Input(String gameId, PlayedMove playedMove, Color color) implements MovePieceUseCase.Input {}

    private final InMemoryActiveGameRepository repository = new InMemoryActiveGameRepository();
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
    @DisplayName("no es el turno de ese color y no guarda nada")
    void not_your_turn() {
        repository.add("match-1", Game.initialGame());

        assertEquals(new MovePieceResult.NotYourTurn(), play("match-1", "e7", "e5", Color.Black));
        assertEquals(Optional.of(Game.initialGame()), repository.find("match-1"));
    }

    @Test
    @DisplayName("jugada ilegal y no guarda nada")
    void illegal_move() {
        repository.add("match-1", Game.initialGame());

        assertEquals(new MovePieceResult.IllegalMove(), play("match-1", "e2", "e5", Color.White));
        assertEquals(Optional.of(Game.initialGame()), repository.find("match-1"));
    }
}
