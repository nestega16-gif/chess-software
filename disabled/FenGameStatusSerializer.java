package software.ulpgc.chess.Infraestructure.adapters;

import software.ulpgc.chess.architecture.model.state.CastlingRights;
import software.ulpgc.chess.architecture.model.state.EnPassantRights;
import software.ulpgc.chess.architecture.model.State;
import software.ulpgc.chess.architecture.model.Color;

import java.util.stream.Collectors;


public class FenGameStatusSerializer implements GameStatusSerializer {
    @Override
    public String serialize(State gameStatus) {
        return String.format("%s %s %s %d %d",
                serialize(gameStatus.activeColor()),
                serialize(gameStatus.castlingRights()),
                serialize(gameStatus.enPassantRights()),
                gameStatus.halfmoveClock(),
                gameStatus.fullmoveNumber()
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
