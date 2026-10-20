package software.ulpgc.chess.adapters;

import software.ulpgc.chess.domain.game.CastlingRights;
import software.ulpgc.chess.domain.game.EnPassantRights;
import software.ulpgc.chess.domain.game.GameStatus;
import software.ulpgc.chess.domain.model.Color;
import software.ulpgc.chess.ports.GameStatusDeserializer;

import java.util.*;

public class FenGameStatusDeserializer implements GameStatusDeserializer {

    @Override
    public GameStatus deserialize(String value) { return deserialize(value.split(" ")); }

    private GameStatus deserialize(String[] fenFields) {
        Color activeColor = Color.fromSymbol(fenFields[0].charAt(0));
        CastlingRights castlingRights = new CastlingRights(fenFields[1].toCharArray());
        EnPassantRights enPassantRights = EnPassantRights.fromSymbol(fenFields[2]);
        int halfmoveClock = Integer.parseInt(fenFields[3]);
        int turn = Integer.parseInt(fenFields[4]);

        return new GameStatus(activeColor, castlingRights, enPassantRights, halfmoveClock, turn);
    }


}
