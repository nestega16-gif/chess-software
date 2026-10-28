package software.ulpgc.chess.architecture.domain.game;

import software.ulpgc.chess.architecture.domain.model.Square;

public record EnPassantRights(EnPassantStatus status, Square square) {

    public static EnPassantRights fromSymbol(String square) {
        EnPassantStatus enPassantStatus = EnPassantStatus.fromSymbol(square.charAt(0));
        if (enPassantStatus == EnPassantStatus.NotAvailable) return new EnPassantRights(enPassantStatus, null);
        else  return new EnPassantRights(enPassantStatus, Square.from(square));
    }

    public boolean passantIsAvailable() {
        return status == EnPassantStatus.Available;
    }
}
