package software.ulpgc.chess.architecture.domain.game;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public record CastlingRights(List<CastlingRightsType> castlingRightsTypes){

    public static CastlingRights from(String symbols) {
        return new CastlingRights(symbols.chars()
                .mapToObj(c -> CastlingRightsType.fromSymbol((char) c))
                .filter(Objects::nonNull)
                .collect(Collectors.toList()));
    }

    public boolean withoutCastlingRights() {
        return castlingRightsTypes.isEmpty();
    }

}
