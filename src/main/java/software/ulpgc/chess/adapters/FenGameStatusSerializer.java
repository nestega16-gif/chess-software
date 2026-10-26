package software.ulpgc.chess.adapters;

import software.ulpgc.chess.domain.game.CastlingRights;
import software.ulpgc.chess.domain.game.CastlingRightsType;
import software.ulpgc.chess.domain.game.EnPassantRights;
import software.ulpgc.chess.domain.game.GameStatus;
import software.ulpgc.chess.domain.model.Color;
import software.ulpgc.chess.ports.GameStatusSerializer;

import java.util.stream.Collectors;


public class FenGameStatusSerializer implements GameStatusSerializer {
    @Override
    public String serialize(GameStatus gameStatus) {
        return String.format("%s %s %s %d %d",
                serialize(gameStatus.activeColor()),
                serialize(gameStatus.castlingRights()),
                serialize(gameStatus.enPassantRights()),
                gameStatus.halfmoveClock(),
                gameStatus.turn()
        );
    }

    private String serialize(Color color) {
        return String.valueOf(color.getSymbol());
    }

    private String serialize(CastlingRights castlingRights) {
        if(castlingRights.withoutCastlingRights()) return "-";
        return castlingRights.castlingRightsTypes().stream()
                .map(type -> Character.toString(type.getSymbol()))
                .collect(Collectors.joining());
    }

    private String serialize(EnPassantRights enPassantRights) {
        return enPassantRights.passantIsAvailable() ? enPassantRights.square().getNotation() : "-";
    }

}
