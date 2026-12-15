package software.ulpgc.chess.Infraestructure.adapters;

import software.ulpgc.chess.architecture.model.state.CastlingRights;
import software.ulpgc.chess.architecture.model.state.EnPassantRights;
import software.ulpgc.chess.architecture.model.State;
import software.ulpgc.chess.architecture.model.Color;

public class FenGameStatusDeserializer implements GameStatusDeserializer {

    @Override
    public State deserialize(String value) { return deserialize(value.split(" ")); }

    private State deserialize(String[] fenFields) {
        Color activeColor = Color.from(fenFields[0].charAt(0));
        CastlingRights castlingRights = CastlingRights.from(fenFields[1]);
        EnPassantRights enPassantRights = EnPassantRights.fromSymbol(fenFields[2]);
        int halfmoveClock = Integer.parseInt(fenFields[3]);
        int fullmoveNumber = Integer.parseInt(fenFields[4]);

        return State.of(activeColor, castlingRights, enPassantRights, halfmoveClock, fullmoveNumber);
    }


}
