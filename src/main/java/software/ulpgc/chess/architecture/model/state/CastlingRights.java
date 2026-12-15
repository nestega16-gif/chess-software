package software.ulpgc.chess.architecture.model.state;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public record CastlingRights(List<CastlingRightsType> castlingRightsTypes){

    public static CastlingRights from(String symbols) {
        return new CastlingRights(symbols.chars()
                .mapToObj(c -> CastlingRightsType.fromSymbol((char) c))
                .collect(Collectors.toList()));
    }
}
