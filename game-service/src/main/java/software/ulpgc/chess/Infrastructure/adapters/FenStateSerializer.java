package software.ulpgc.chess.Infrastructure.adapters;

import software.ulpgc.chess.architecture.model.State;
import software.ulpgc.chess.architecture.model.state.CastlingRights;
import software.ulpgc.chess.architecture.model.state.EnPassantRights;

import java.util.stream.Collectors;

public class FenStateSerializer implements StateSerializer{

    @Override
    public String serialize(State state) {
        return String.format("%s %s %s %d %d",
                state.activeColor().getSymbol(),
                castlingOf(state),
                enPassantOf(state),
                state.halfmoveClock(),
                state.fullmoveNumber()
        );
    }

    private String castlingOf(State state) {
        return state.castlingRights().map(this::serialize).orElse("-");
    }

    private String serialize(CastlingRights castlingRights) {
        return castlingRights.castlingRightsTypes().stream()
                .map(type -> Character.toString(type.getSymbol()))
                .collect(Collectors.joining());
    }

    private String enPassantOf(State state) {
        return state.enPassantRights().map(this::serialize).orElse("-");
    }

    private String serialize(EnPassantRights enPassantRights) {
        return enPassantRights.square().getNotation();
    }
}
