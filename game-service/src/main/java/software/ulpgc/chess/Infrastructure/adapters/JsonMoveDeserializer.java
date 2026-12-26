package software.ulpgc.chess.Infrastructure.adapters;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import software.ulpgc.chess.architecture.model.Color;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.PlayedMove;
import software.ulpgc.chess.architecture.model.PromotionPiece;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.usecases.MovePieceUseCase;

import java.util.Optional;
import java.util.regex.Pattern;

public class JsonMoveDeserializer implements MoveDeserializer {
    private static final Pattern MOVE_FORMAT = Pattern.compile("[a-h][1-8][a-h][1-8][qrbn]?");
    private static final Pattern COLOR_FORMAT = Pattern.compile("[wb]");

    private final Gson gson = new Gson();

    private record MoveBody(String move, String color) {}

    private record Request(String gameId, PlayedMove playedMove, Color color) implements MovePieceUseCase.Input {}

    @Override
    public MovePieceUseCase.Input deserialize(String gameId, String body) {
        return toRequest(gameId, parse(body));
    }

    private MoveBody parse(String body) {
        try {
            return Optional.ofNullable(gson.fromJson(body, MoveBody.class))
                    .orElseThrow(() -> new IllegalArgumentException("empty body"));
        } catch (JsonParseException e) {
            throw new IllegalArgumentException("malformed JSON", e);
        }
    }

    private Request toRequest(String gameId, MoveBody body) {
        return new Request(gameId, playedMoveOf(body), colorOf(body));
    }

    private PlayedMove playedMoveOf(MoveBody body) {
        return playedMoveOf(checked(body.move(), MOVE_FORMAT, "move"));
    }

    private Color colorOf(MoveBody body) {
        return Color.from(checked(body.color(), COLOR_FORMAT, "color").charAt(0));
    }

    private String checked(String value, Pattern format, String field) {
        if (value == null || !format.matcher(value).matches())
            throw new IllegalArgumentException("invalid " + field + ": " + value);
        return value;
    }

    private PlayedMove playedMoveOf(String move) {
        return new PlayedMove(moveOf(move), promotionPieceOf(move));
    }

    private Move moveOf(String move) {
        return new Move(Square.from(move.substring(0, 2)), Square.from(move.substring(2, 4)));
    }

    private Optional<PromotionPiece> promotionPieceOf(String move) {
        return move.length() == 5 ? Optional.of(promotionPieceOf(move.charAt(4))) : Optional.empty();
    }

    private PromotionPiece promotionPieceOf(char symbol) {
        return switch (symbol) {
            case 'q' -> PromotionPiece.Queen;
            case 'r' -> PromotionPiece.Rook;
            case 'b' -> PromotionPiece.Bishop;
            case 'n' -> PromotionPiece.Knight;
            default -> throw new IllegalArgumentException("invalid promotion piece: " + symbol);
        };
    }
}
