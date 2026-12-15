package software.ulpgc.chess.architecture.model.board;

import java.util.Arrays;

public enum File {
    A('a'), B('b'), C('c'), D('d'), E('e'), F('f'), G('g'), H('h');

    private final char symbol;
    File(char symbol) {
        this.symbol = symbol;
    }

    public char getSymbol() {
        return symbol;
    }

    public int getValue() {return symbol - 'a' + 1; }

    public static File from(char targetSymbol) {
        return Arrays.stream(File.values()).filter(file -> file.getSymbol() == targetSymbol).findFirst().orElse(null);
    }
}
