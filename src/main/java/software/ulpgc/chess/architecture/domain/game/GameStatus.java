package software.ulpgc.chess.architecture.domain.game;

import software.ulpgc.chess.architecture.domain.model.Color;

public record GameStatus(Color activeColor, CastlingRights castlingRights, EnPassantRights enPassantRights, int halfmoveClock, int turn) {

    public static GameStatus of(Color activeColor, CastlingRights castlingRights, EnPassantRights enPassantRights, int halfmoveClock, int turn) {
        return new GameStatus(activeColor, castlingRights, enPassantRights, halfmoveClock, turn);
    }
}
