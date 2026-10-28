package software.ulpgc.chess.architecture.domain.game;

public enum EnPassantStatus {
    Available, NotAvailable;

    public static EnPassantStatus fromSymbol(char symbol) {
        return symbol == '-' ? NotAvailable : Available;
    }
}
