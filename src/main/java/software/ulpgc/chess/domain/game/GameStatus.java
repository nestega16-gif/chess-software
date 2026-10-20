package software.ulpgc.chess.domain.game;

import software.ulpgc.chess.domain.model.Color;

public record GameStatus(Color activeColor, CastlingRights castlingRights, EnPassantRights enPassantRights, int halfmoveClock, int turn) {

}
