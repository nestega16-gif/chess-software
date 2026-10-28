package software.ulpgc.chess.Infraestructure.adapters;

import software.ulpgc.chess.architecture.domain.game.CastlingRights;
import software.ulpgc.chess.architecture.domain.game.EnPassantRights;
import software.ulpgc.chess.architecture.domain.game.GameStatus;
import software.ulpgc.chess.architecture.domain.model.Color;
import software.ulpgc.chess.architecture.ports.GameStatusDeserializer;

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
