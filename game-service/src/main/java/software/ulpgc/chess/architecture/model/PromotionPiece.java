package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.PieceType;

public enum PromotionPiece {
    Rook, Queen, Knight, Bishop;

    public PieceType toPieceType() {
        return switch (this) {
            case Rook -> PieceType.Rook;
            case Queen -> PieceType.Queen;
            case Knight -> PieceType.Knight;
            case Bishop -> PieceType.Bishop;
        };
    }
}
