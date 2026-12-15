package software.ulpgc.chess.architecture.model.board;

import software.ulpgc.chess.architecture.model.Color;

import java.util.Locale;

public record Piece(PieceType type, Color color) {
    public boolean isPawn() {return this.type == PieceType.Pawn; }

    public boolean isRook() {return this.type == PieceType.Rook; }

    public boolean isQueen() {return this.type == PieceType.Queen; }

    public boolean isKnight() {return this.type == PieceType.Knight; }

    public boolean isBishop() {return this.type == PieceType.Bishop; }

    public boolean isKing() {return this.type == PieceType.King; }

    public boolean isWhite(){ return this.color == Color.White; }

    public boolean isBlack(){ return this.color == Color.Black; }

    public static Piece from(String symbol){
        return new Piece(extractPiece(symbol), extractColor(symbol));
    }

    private static Color extractColor(String symbol) {
        return Character.isUpperCase(symbol.charAt(0)) ? Color.White : Color.Black;
    }

    private static PieceType extractPiece(String symbol) {
        return PieceType.from(symbol.toUpperCase(Locale.ROOT).charAt(0));
    }
}
