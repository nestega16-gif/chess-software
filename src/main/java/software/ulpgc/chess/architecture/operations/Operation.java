package software.ulpgc.chess.architecture.operations;

public interface Operation<I,O> {
    O execute(I input);
}
