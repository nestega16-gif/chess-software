package software.ulpgc.chess.infrastructure.adapters;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import software.ulpgc.chess.architecture.model.Clock;
import software.ulpgc.chess.architecture.model.Color;
import software.ulpgc.chess.architecture.model.Match;
import software.ulpgc.chess.architecture.model.Outcome;

import java.time.Instant;
import java.util.Locale;

public class JsonMatchSerializer implements MatchSerializer {
    private final Gson gson = new GsonBuilder().serializeNulls().create();

    private record MatchJson(String id, String start, String whitePlayer, String blackPlayer, ClockJson clock, Character agreementOffer, OutcomeJson outcome) {}

    private record ClockJson(long whiteMillis, long blackMillis, char activeColor, String startOfTurn, String serverTime) {}

    private record OutcomeJson(String termination, Character winner) {}

    @Override
    public String serialize(Match match) {
        return gson.toJson(toJson(match));
    }

    private MatchJson toJson(Match match) {
        return new MatchJson(
                match.id(),
                match.start().toString(),
                match.whitePlayer().id(),
                match.blackPlayer().id(),
                toJson(match.clock()),
                match.agreementOffer().map(Color::getSymbol).orElse(null),
                match.outcome().map(this::toJson).orElse(null));
    }

    private ClockJson toJson(Clock clock) {
        return new ClockJson(
                clock.white().toMillis(),
                clock.black().toMillis(),
                clock.activeColor().getSymbol(),
                clock.startOfTurn().toString(),
                Instant.now().toString());
    }

    private OutcomeJson toJson(Outcome outcome) {
        return new OutcomeJson(outcome.termination().name().toLowerCase(Locale.ROOT), outcome.winner().map(Color::getSymbol).orElse(null));
    }
}
