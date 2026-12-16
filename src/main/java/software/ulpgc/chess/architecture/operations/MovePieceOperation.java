package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.domain.MoveValidator;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Move;

public class MovePieceOperation implements Operation<MovePieceOperation.Input, Game>{

    public interface Input { Move nextMove(); Game game(); }
    @Override
    public Game execute(MovePieceOperation.Input input) {
        ///if(! new MoveValidator(input.game().position()).isValid(input.nextMove()))  return null;
        return null; ///Game.add(input.nextMove());
    }

}
