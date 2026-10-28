package software.ulpgc.chess.architecture.domain.game;

import java.util.ArrayList;
import java.util.List;

public record CastlingRights(List<CastlingRightsType> castlingRightsTypes){

    public CastlingRights(char... symbols) {
        this(new ArrayList<>());
        if(CastlingRightsType.fromSymbol(symbols[0]) == null) return;
        for (char s : symbols) castlingRightsTypes.add(CastlingRightsType.fromSymbol(s));
    }

    public boolean withoutCastlingRights() {
        return castlingRightsTypes.isEmpty();
    }

}
