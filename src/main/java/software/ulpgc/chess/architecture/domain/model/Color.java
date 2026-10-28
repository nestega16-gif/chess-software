package software.ulpgc.chess.architecture.domain.model;

import java.util.Arrays;

public enum Color {
    Black('b'), White('w');
    private final char symbol;
    Color(char symbol) {
        this.symbol = symbol;
    }
    public char getSymbol() { return symbol; }

    public static Color fromSymbol(char symbol) {
        return Arrays.stream(Color.values()).filter(color -> color.symbol == symbol).findFirst().orElse(null);
    }
}
