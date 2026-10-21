package software.ulpgc.chess.adapters;

import software.ulpgc.chess.domain.game.CastlingRights;
import software.ulpgc.chess.domain.game.CastlingRightsType;
import software.ulpgc.chess.domain.game.EnPassantRights;
import software.ulpgc.chess.domain.game.GameStatus;
import software.ulpgc.chess.ports.GameStatusSerializer;

import java.util.StringJoiner;

public class FenGameStatusSerializer implements GameStatusSerializer {
    @Override
    public String serialize(GameStatus gameStatus) {
        StringJoiner joiner = new StringJoiner(" ");
        joiner.add(String.valueOf(gameStatus.activeColor().getSymbol()));
        joiner.add(serialize(gameStatus.castlingRights()));
        joiner.add(serialize(gameStatus.enPassantRights()));
        joiner.add(String.valueOf(gameStatus.halfmoveClock()));
        joiner.add(String.valueOf(gameStatus.turn()));
        return joiner.toString();
    }


    private String serialize(CastlingRights inputCastlingRights) {
        if(inputCastlingRights.withoutCastlingRights()) return "-";
        StringBuilder outputCastlingRights = new StringBuilder();
        for(CastlingRightsType castlingRightType : inputCastlingRights.castlingRightsTypes())
            outputCastlingRights.append(castlingRightType.getSymbol());
        return outputCastlingRights.toString();
    }

    private String serialize(EnPassantRights enPassantRights) {
        if(! enPassantRights.passantIsAvailable()) return "-";
        return String.valueOf(enPassantRights.square().file().getSymbol()) +
                enPassantRights.square().rank().getValue();
    }

}
