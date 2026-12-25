package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.Color;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.model.state.EnPassantRights;

import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

public class SpecialEndingDetector {
    private static final int REPETITIONS = 3;
    private static final int FIFTY_MOVES_IN_HALFMOVES = 100;

    private final Game game;

    public SpecialEndingDetector(Game game) {
        this.game = game;
    }

    public boolean isThreefoldRepetition() {
        return previousPositions().filter(this::isSameAsCurrent).count() >= REPETITIONS - 1;
    }

    public boolean isFiftyMoveRule() {
        return game.position().state().halfmoveClock() >= FIFTY_MOVES_IN_HALFMOVES;
    }

    public boolean isInsufficientMaterial() {
        return isOnlyOneKnightLeft() || areOnlyBishopsOnSameColorLeft();
    }

    private Stream<Position> previousPositions() {
        return Stream.iterate(Game.initialGame(),
                previous -> previous.moves().size() < game.moves().size(),
                previous -> new MoveExecutor(previous).execute(game.moves().get(previous.moves().size())))
                .map(Game::position);
    }

    private boolean isSameAsCurrent(Position previous) {
        return previous.board().equals(game.position().board())
                && previous.state().activeColor() == game.position().state().activeColor()
                && previous.state().castlingRights().equals(game.position().state().castlingRights())
                && usableEnPassant(previous).equals(usableEnPassant(game.position()));
    }

    private Optional<EnPassantRights> usableEnPassant(Position position) {
        return position.state().enPassantRights().filter(rights -> canCaptureEnPassant(position, rights.square()));
    }

    private boolean canCaptureEnPassant(Position position, Square target) {
        return activePawnSquares(position)
                .map(from -> new Move(from, target))
                .anyMatch(new MoveValidator(position, Optional.empty())::isValid);
    }

    private Stream<Square> activePawnSquares(Position position) {
        return activeSquares(position).filter(square -> position.pieceAt(square).isPawn());
    }

    private Stream<Square> activeSquares(Position position) {
        return position.state().activeColor() == Color.White ? position.whitePieceSquares() : position.blackPieceSquares();
    }

    private boolean isOnlyOneKnightLeft() {
        return piecesWithoutKings().count() == 1 && piecesWithoutKings().allMatch(entry -> entry.getValue().isKnight());
    }

    private boolean areOnlyBishopsOnSameColorLeft() {
        return piecesWithoutKings().allMatch(entry -> entry.getValue().isBishop())
                && piecesWithoutKings().map(entry -> isLight(entry.getKey())).distinct().count() <= 1;
    }

    private Stream<Map.Entry<Square, Piece>> piecesWithoutKings() {
        return game.position().board().pieces().entrySet().stream().filter(entry -> !entry.getValue().isKing());
    }

    private boolean isLight(Square square) {
        return (square.file().getValue() + square.rank().getValue()) % 2 != 0;
    }
}
