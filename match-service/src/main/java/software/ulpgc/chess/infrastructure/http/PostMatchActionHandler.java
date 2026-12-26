package software.ulpgc.chess.infrastructure.http;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.architecture.model.Player;
import software.ulpgc.chess.architecture.usecases.AcceptAgreementUseCase;
import software.ulpgc.chess.architecture.usecases.DeclineAgreementUseCase;
import software.ulpgc.chess.architecture.usecases.MatchActionResult;
import software.ulpgc.chess.architecture.usecases.OfferAgreementUseCase;
import software.ulpgc.chess.architecture.usecases.ResignMatchUseCase;
import software.ulpgc.chess.architecture.usecases.UseCase;
import software.ulpgc.chess.infrastructure.adapters.PlayerDeserializer;

public class PostMatchActionHandler implements Handler {
    private final UseCase<? super Request, MatchActionResult> action;
    private final PlayerDeserializer deserializer;
    private final MatchActionResponder responder = new MatchActionResponder();

    public record Request(String matchId, Player player) implements
            ResignMatchUseCase.Input, OfferAgreementUseCase.Input, AcceptAgreementUseCase.Input, DeclineAgreementUseCase.Input {}

    public PostMatchActionHandler(UseCase<? super Request, MatchActionResult> action, PlayerDeserializer deserializer) {
        this.action = action;
        this.deserializer = deserializer;
    }

    @Override
    public void handle(Context context) {
        responder.respond(context, action.execute(requestOf(context)));
    }

    private Request requestOf(Context context) {
        return new Request(context.pathParam("id"), deserializer.deserialize(context.body()));
    }
}
