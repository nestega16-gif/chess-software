package software.ulpgc.chess.domain.game;

public enum EnPassantStatus {
    Available, NotAvailable;

    public static EnPassantStatus fromSymbol(char symbol) {
        return symbol == '-' ? NotAvailable : Available;
    }
}
