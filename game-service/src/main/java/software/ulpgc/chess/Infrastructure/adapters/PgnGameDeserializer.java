package software.ulpgc.chess.Infrastructure.adapters;

import software.ulpgc.chess.architecture.domain.MoveExecutor;
import software.ulpgc.chess.architecture.domain.MoveValidator;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.PlayedMove;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.PromotionPiece;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.PieceType;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Reconstruye una partida a partir del texto que genera PgnGameSerializer ("1.e4 e5 2.Nf3 ..."):
 * rejuega cada jugada SAN desde la posición inicial buscando la única jugada legal que encaja.
 */
public class PgnGameDeserializer implements GameDeserializer {
    private static final Pattern MOVE_NUMBER = Pattern.compile("^\\d+\\.");
    private static final Pattern SAN = Pattern.compile(
            "(?<piece>[KQRBN])?(?<from>[a-h]?[1-8]?)x?(?<to>[a-h][1-8])(=(?<promotion>[QRBN]))?[+#]?");

    @Override
    public Game deserialize(String text) {
        return sanMoves(text).reduce(Game.initialGame(), this::play, (previous, next) -> next);
    }

    private Stream<String> sanMoves(String text) {
        return Arrays.stream(text.trim().split("\\s+"))
                .map(token -> MOVE_NUMBER.matcher(token).replaceFirst(""))
                .filter(san -> !san.isEmpty());
    }

    private Game play(Game game, String san) {
        return new MoveExecutor(game).execute(playedMoveOf(game.position(), san));
    }

    private PlayedMove playedMoveOf(Position position, String san) {
        if (san.startsWith("O-O")) return new PlayedMove(castlingOf(position, san), Optional.empty());
        return playedMoveOf(position, parsed(san));
    }

    private Move castlingOf(Position position, String san) {
        return new Move(kingSquare(position), Square.from(castlingFile(san) + kingSquare(position).getNotation().substring(1)));
    }

    private Square kingSquare(Position position) {
        return position.board().kingSquare(position.state().activeColor());
    }

    private String castlingFile(String san) {
        return san.startsWith("O-O-O") ? "c" : "g";
    }

    private Matcher parsed(String san) {
        return Optional.of(SAN.matcher(san))
                .filter(Matcher::matches)
                .orElseThrow(() -> new IllegalArgumentException("invalid SAN move: " + san));
    }

    private PlayedMove playedMoveOf(Position position, Matcher san) {
        return new PlayedMove(moveOf(position, san, promotionOf(san)), promotionOf(san));
    }

    private Move moveOf(Position position, Matcher san, Optional<PromotionPiece> promotion) {
        return position.board().pieces().entrySet().stream()
                .filter(entry -> isCandidate(position, entry.getValue(), san))
                .map(Map.Entry::getKey)
                .filter(from -> matchesOrigin(from, san.group("from")))
                .map(from -> new Move(from, Square.from(san.group("to"))))
                .filter(move -> new MoveValidator(position, promotion).isValid(move))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("illegal SAN move: " + san.group()));
    }

    private boolean matchesOrigin(Square from, String origin) {
        return origin.chars().allMatch(c -> from.getNotation().indexOf(c) >= 0);
    }

    private boolean isCandidate(Position position, Piece piece, Matcher san) {
        return piece.color() == position.state().activeColor() && piece.type() == pieceTypeOf(san);
    }

    private PieceType pieceTypeOf(Matcher san) {
        return san.group("piece") == null ? PieceType.Pawn : PieceType.from(san.group("piece").charAt(0));
    }

    private Optional<PromotionPiece> promotionOf(Matcher san) {
        return Optional.ofNullable(san.group("promotion")).map(letter -> promotionPieceOf(letter.charAt(0)));
    }

    private PromotionPiece promotionPieceOf(char letter) {
        return switch (letter) {
            case 'Q' -> PromotionPiece.Queen;
            case 'R' -> PromotionPiece.Rook;
            case 'B' -> PromotionPiece.Bishop;
            default -> PromotionPiece.Knight;
        };
    }
}
