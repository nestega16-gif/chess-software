package software.ulpgc.chess.architecture.model.board;

import java.util.EnumSet;

public enum PieceType {
    Pawn('P'),
    Rook('R'),
    Queen('Q'),
    Knight('N'),
    Bishop('B'),
    King('K');

    private final char symbol;
    PieceType(char symbol) { this.symbol = symbol; }

    public char getSymbol() { return symbol; }

    public static PieceType from(char symbol) {
        return EnumSet.allOf(PieceType.class).stream().filter(p -> p.symbol == symbol).findFirst().orElse(null);
    }

}
