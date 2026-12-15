package software.ulpgc.chess.architecture.model.state;

import java.util.Arrays;

public enum CastlingRightsType {
    WhiteKingSide('K'),
    WhiteQueenSide('Q'),
    BlackKingSide('k'),
    BlackQueenSide('q');

    private final char symbol;

    CastlingRightsType(char symbol) { this.symbol = symbol; }

    public char getSymbol() { return symbol; }

    public static CastlingRightsType fromSymbol(char symbol) {
        return Arrays.stream(CastlingRightsType.values()).filter(r -> r.symbol == symbol).findFirst().orElse(null);
    }

}
