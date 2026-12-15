package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.model.Game;

import javax.lang.model.type.NullType;

public class CreateInitialGameOperation implements Operation<NullType, Game>{

    @Override
    public Game execute(NullType input) {
        return Game.initialGame();
    }
}
