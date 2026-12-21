package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.PlayedMove;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.File;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Rank;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Optional;

public class MoveExecutor {
    private final Game game;

    public MoveExecutor(Game game) {
        this.game = game;
    }

    public Game execute(PlayedMove nextPlayedMove) {
        return game.with(normalized(nextPlayedMove), reevaluatePosition(nextPlayedMove));
    }

    private PlayedMove normalized(PlayedMove nextPlayedMove) {
        if (isPromotion(game.position(), nextPlayedMove.move())) return nextPlayedMove;
        return new PlayedMove(nextPlayedMove.move(), Optional.empty());
    }

    private Position reevaluatePosition(PlayedMove playedMove) {
        return reevaluate(game.position().after(playedMove.move()), playedMove);
    }

    private Position reevaluate(Position next, PlayedMove playedMove) {
        if (isCastling(game.position(), playedMove.move())) return withCastledRook(next, playedMove);
        if (isEnPassant(game.position(), playedMove.move())) return withoutCapturedPawn(next, playedMove);
        if (isPromotion(game.position(), playedMove.move())) return withPromotedPiece(next, playedMove);
        return next;
    }

    private boolean isCastling(Position position, Move move) {
        return position.pieceAt(move.from()).isKing() && move.fileDistance() == 2;
    }

    private boolean isEnPassant(Position position, Move move) {
        return position.pieceAt(move.from()).isPawn() && move.fileDistance() == 1 && position.pieceAt(move.to()) == null;
    }

    private boolean isPromotion(Position position, Move move) {
        return position.pieceAt(move.from()).isPawn() && (move.to().rank() == Rank.R8 || move.to().rank() == Rank.R1);
    }

    private Position withPromotedPiece(Position position, PlayedMove playedMove) {
        return new Position(position.board().with(playedMove.move().to(), promotedPiece(playedMove)), position.state());
    }

    private Piece promotedPiece(PlayedMove playedMove) {
        return new Piece(playedMove.promotionPiece().orElseThrow().toPieceType(), game.position().pieceAt(playedMove.move().from()).color());
    }

    private Position withCastledRook(Position position, PlayedMove playedMove) {
        return new Position(position.board().move(rookCastlingMove(playedMove.move())), position.state());
    }

    private Move rookCastlingMove(Move move) {
        Rank rank = move.from().rank();
        return move.fileDifference() > 0
                ? new Move(new Square(File.H, rank), new Square(File.F, rank))
                : new Move(new Square(File.A, rank), new Square(File.D, rank));
    }

    private Position withoutCapturedPawn(Position position, PlayedMove playedMove) {
        return new Position(position.board().without(capturedPawnSquare(playedMove.move())), position.state());
    }

    private Square capturedPawnSquare(Move move) {
        return new Square(move.to().file(), move.from().rank());
    }
}
