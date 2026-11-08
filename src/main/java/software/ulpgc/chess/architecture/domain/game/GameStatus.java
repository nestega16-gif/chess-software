package software.ulpgc.chess.architecture.domain.game;

import software.ulpgc.chess.architecture.domain.model.Color;

public record GameStatus(Color activeColor, CastlingRights castlingRights, EnPassantRights enPassantRights, int halfmoveClock, int fullmoveNumber) {

    public static GameStatus of(Color activeColor, CastlingRights castlingRights, EnPassantRights enPassantRights, int halfmoveClock, int fullmoveNumber) {
        return new GameStatus(activeColor, castlingRights, enPassantRights, halfmoveClock, fullmoveNumber);
    }
}
