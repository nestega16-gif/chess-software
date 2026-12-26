package software.ulpgc.chess.infrastructure.http;

import io.javalin.http.Context;
import software.ulpgc.chess.architecture.usecases.MatchActionResult;

class MatchActionResponder {
    void respond(Context context, MatchActionResult result) {
        switch (result) {
            case SUCCESS -> context.status(204);
            case MATCH_NOT_FOUND -> context.status(404).result("match not found");
            case NOT_A_PLAYER -> context.status(403).result("not a player of this match");
            case ALREADY_FINISHED -> context.status(409).result("match already finished");
            case ALREADY_OFFERED -> context.status(409).result("agreement already offered");
            case NO_OFFER -> context.status(409).result("no agreement offer to answer");
            case TIME_REMAINING -> context.status(409).result("there is still time remaining");
        }
    }
}
