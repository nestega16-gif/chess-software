package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.state.CastlingRights;
import software.ulpgc.chess.architecture.model.state.EnPassantRights;

import java.util.Optional;

public record State(Color activeColor, Optional<CastlingRights> castlingRights, Optional<EnPassantRights> enPassantRights, int halfmoveClock, int fullmoveNumber) {

    static State initialState(){
        return new State(
                Color.White,
                Optional.of(CastlingRights.from("KQkq")),
                Optional.empty(),
                0,
                0
        );
    }

    public boolean hasCastlingRights() { return castlingRights.isPresent(); }

    public boolean hasEnPassantRights() { return enPassantRights.isPresent(); }
}
