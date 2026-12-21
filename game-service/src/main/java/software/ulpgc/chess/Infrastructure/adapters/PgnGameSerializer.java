package software.ulpgc.chess.Infrastructure.adapters;

import software.ulpgc.chess.architecture.domain.CheckDetector;
import software.ulpgc.chess.architecture.domain.CheckmateDetector;
import software.ulpgc.chess.architecture.domain.MoveExecutor;
import software.ulpgc.chess.architecture.domain.MoveValidator;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.PlayedMove;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.PromotionPiece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;


public class PgnGameSerializer implements GameSerializer {

    @Override
    public String serialize(Game game) {
        return numbered(sanMoves(game.moves()));
    }

    private List<String> sanMoves(List<PlayedMove> moves) {
        return gamesBeforeEachMove(moves).map(before -> san(before, moves.get(before.moves().size()))).toList();
    }

    private Stream<Game> gamesBeforeEachMove(List<PlayedMove> moves) {
        return Stream.iterate(Game.initialGame(),
                game -> game.moves().size() < moves.size(),
                game -> new MoveExecutor(game).execute(moves.get(game.moves().size())));
    }

    private String numbered(List<String> sanMoves) {
        return IntStream.range(0, sanMoves.size())
                .mapToObj(i -> i % 2 == 0 ? moveNumber(i) + sanMoves.get(i) : sanMoves.get(i))
                .collect(Collectors.joining(" "));
    }

    private String moveNumber(int index) {
        return (index / 2 + 1) + ".";
    }

    private String san(Game before, PlayedMove playedMove) {
        return body(before.position(), playedMove) + suffix(new MoveExecutor(before).execute(playedMove).position());
    }

    private String body(Position position, PlayedMove playedMove) {
        if (isCastling(position, playedMove.move())) return castling(playedMove.move());
        return pieceLetter(position, playedMove.move())
                + disambiguation(position, playedMove.move())
                + capture(position, playedMove.move())
                + playedMove.move().to().getNotation()
                + promotion(playedMove.promotionPiece());
    }

    private boolean isCastling(Position position, Move move) {
        return position.pieceAt(move.from()).isKing() && move.fileDistance() == 2;
    }

    private String castling(Move move) {
        return move.fileDifference() > 0 ? "O-O" : "O-O-O";
    }

    private String pieceLetter(Position position, Move move) {
        return position.pieceAt(move.from()).isPawn() ? "" : String.valueOf(position.pieceAt(move.from()).type().getSymbol());
    }

    private String capture(Position position, Move move) {
        if (!isCapture(position, move)) return "";
        return position.pieceAt(move.from()).isPawn() ? move.from().file().getSymbol() + "x" : "x";
    }

    private boolean isCapture(Position position, Move move) {
        return position.pieceAt(move.to()) != null || isEnPassant(position, move);
    }

    private boolean isEnPassant(Position position, Move move) {
        return position.pieceAt(move.from()).isPawn() && move.fileDistance() == 1;
    }

    private String disambiguation(Position position, Move move) {
        if (position.pieceAt(move.from()).isPawn()) return "";
        return disambiguation(move.from(), rivals(position, move));
    }

    private String disambiguation(Square from, List<Square> rivals) {
        if (rivals.isEmpty()) return "";
        if (rivals.stream().noneMatch(rival -> rival.file() == from.file())) return String.valueOf(from.file().getSymbol());
        if (rivals.stream().noneMatch(rival -> rival.rank() == from.rank())) return String.valueOf(from.rank().getValue());
        return from.getNotation();
    }

    private List<Square> rivals(Position position, Move move) {
        return position.board().pieces().entrySet().stream()
                .filter(entry -> !entry.getKey().equals(move.from()))
                .filter(entry -> entry.getValue().equals(position.pieceAt(move.from())))
                .map(Map.Entry::getKey)
                .filter(square -> new MoveValidator(position, Optional.empty()).isValid(new Move(square, move.to())))
                .toList();
    }

    private String promotion(Optional<PromotionPiece> promotionPiece) {
        return promotionPiece.map(piece -> "=" + piece.toPieceType().getSymbol()).orElse("");
    }

    private String suffix(Position after) {
        if (new CheckmateDetector(after).isCheckmate()) return "#";
        return new CheckDetector(after).isInCheck(after.state().activeColor()) ? "+" : "";
    }
}
