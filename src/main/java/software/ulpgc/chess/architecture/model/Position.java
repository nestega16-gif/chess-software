package software.ulpgc.chess.architecture.model;


import software.ulpgc.chess.architecture.model.board.File;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Rank;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.model.state.EnPassantRights;

import java.util.Optional;
import java.util.stream.Stream;

public record Position(Board board, State state) {
    static Position initialPosition() {
        return new Position(Board.initialBoard(), State.initialState());
    }

    public Position after(Move move) {
        return new Position(board.move(move), stateAfter(move));
    }

    private State stateAfter(Move move) {
        return new State(
                state.changeColor(),
                state.castlingRights().flatMap(rights -> rights.after(move)),
                enPassantRightsAfter(move),
                halfmoveClockAfter(move),
                fullmoveNumberAfter(move)
        );
    }

    private int fullmoveNumberAfter(Move move) {
        return state.activeColor() == Color.Black ? state.fullmoveNumber()+1 : state().fullmoveNumber();
    }

    private Optional<EnPassantRights> enPassantRightsAfter(Move move) {
        if (!isPawnDoubleStep(move)) return Optional.empty();
        return Optional.of(new EnPassantRights(skippedSquare(move)));
    }

    private boolean isPawnDoubleStep(Move move) {
        return board.pieceAt(move.from()).isPawn() && move.isDoubleStep();
    }

    private Square skippedSquare(Move move) {
        return new Square(move.from().file(), Rank.from(move.from().rank().getValue() + Integer.signum(move.rankDifference())));
    }

    private int halfmoveClockAfter(Move move) {
        if(board.pieceAt(move.from()).isPawn() || board.pieceAt(move.to()) != null) return 0;
        return state.halfmoveClock() + 1;
    }

    public Piece pieceAt(Square square) { return board.pieceAt(square); }

    public boolean isPathClear(Move move) {return board().isPathClear(move);}

    public boolean hasEnPassantRights() { return state.hasEnPassantRights(); }

    public Stream<Square> whitePieceSquares() {return board().whitePieceSquares(); }

    public Stream<Square> blackPieceSquares(){  return board().blackPieceSquares(); }
}
