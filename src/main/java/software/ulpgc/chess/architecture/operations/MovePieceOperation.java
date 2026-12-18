package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.domain.MoveValidator;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.PromotionPiece;
import software.ulpgc.chess.architecture.model.board.File;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Rank;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Optional;

public class MovePieceOperation implements Operation<MovePieceOperation.Input, Optional<Game>> {

    public interface Input { Move nextMove(); Game game(); Optional<PromotionPiece> promotionPiece(); }

    @Override
    public Optional<Game> execute(MovePieceOperation.Input input) {
        if (notValidMove(input)) return Optional.empty();
        return Optional.of(nextGame(input));
    }

    private boolean notValidMove(Input input) {
        return !new MoveValidator(input.game().position()).isValid(input.nextMove()) || missingPromotionPiece(input);
    }

    private boolean missingPromotionPiece(Input input) {
        return isPromotion(input.game().position(), input.nextMove()) && input.promotionPiece().isEmpty();
    }

    private Game nextGame(Input input) {
        return input.game().with(input.nextMove(), reevaluatePosition(input));
    }

    private Position reevaluatePosition(Input input) {
        Position position = input.game().position();
        Move move = input.nextMove();
        Position next = position.after(move);
        if (isCastling(position, move)) return withBoardMove(next, rookCastlingMove(move));
        if (isEnPassant(position, move)) return new Position(next.board().without(capturedPawnSquare(move)), next.state());
        if (isPromotion(position, move)) return withPromotedPiece(next, move.to(), promotedPiece(position, move, input.promotionPiece().orElseThrow()));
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

    private Piece promotedPiece(Position position, Move move, PromotionPiece promotionPiece) {
        return new Piece(promotionPiece.toPieceType(), position.pieceAt(move.from()).color());
    }

    private Position withPromotedPiece(Position position, Square square, Piece piece) {
        return new Position(position.board().with(square, piece), position.state());
    }

    private Position withBoardMove(Position position, Move move) {
        return new Position(position.board().move(move), position.state());
    }

    private Move rookCastlingMove(Move move) {
        Rank rank = move.from().rank();
        return move.fileDifference() > 0
                ? new Move(new Square(File.H, rank), new Square(File.F, rank))
                : new Move(new Square(File.A, rank), new Square(File.D, rank));
    }

    private Square capturedPawnSquare(Move move) {
        return new Square(move.to().file(), move.from().rank());
    }
}
