package software.ulpgc.chess.architecture.model;


import java.util.Arrays;

public enum Color {
    Black('b'), White('w');

    private final char symbol;
    Color(char symbol) {
        this.symbol = symbol;
    }
    public char getSymbol() { return symbol; }

    public Color opposite() { return this == White ? Black : White; }

    public static
    Color from(char symbol) {
        return Arrays.stream(Color.values()).filter(color -> color.symbol == symbol).findFirst().orElse(null);
    }
}