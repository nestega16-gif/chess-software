package software.ulpgc.chess.architecture.model.state;

import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

public record CastlingRights(List<CastlingRightsType> castlingRightsTypes){

    public static CastlingRights from(String symbols) {
        return new CastlingRights(symbols.chars()
                .mapToObj(c -> CastlingRightsType.fromSymbol((char) c))
                .collect(Collectors.toList()));
    }

    public Optional<CastlingRights> after(Move move) {
        List<CastlingRightsType> remaining = castlingRightsTypes.stream()
                .filter(type -> !isLostBy(type, move))
                .toList();
        return remaining.isEmpty() ? Optional.empty() : Optional.of(new CastlingRights(remaining));
    }

    private static boolean isLostBy(CastlingRightsType type, Move move) {
        return touches(move, kingSquare(type)) || touches(move, rookSquare(type));
    }

    private static boolean touches(Move move, Square square) {
        return move.from().equals(square) || move.to().equals(square);
    }

    private static Square kingSquare(CastlingRightsType type) {
        return switch (type) {
            case WhiteKingSide, WhiteQueenSide -> Square.from("e1");
            case BlackKingSide, BlackQueenSide -> Square.from("e8");
        };
    }

    private static Square rookSquare(CastlingRightsType type) {
        return switch (type) {
            case WhiteQueenSide -> Square.from("a1");
            case WhiteKingSide -> Square.from("h1");
            case BlackQueenSide -> Square.from("a8");
            case BlackKingSide -> Square.from("h8");
        };
    }
}
