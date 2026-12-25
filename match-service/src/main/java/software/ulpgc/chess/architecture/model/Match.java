package software.ulpgc.chess.architecture.model;




import java.time.Instant;
import java.util.Optional;

public record Match(String id, Instant start, Player whitePlayer, Player blackPlayer, Clock clock, Optional<Outcome> outcome) {
    public Match afterMove(Instant now){
        return new Match(id, start, whitePlayer, blackPlayer, clock.afterMove(now), Optional.empty());
    }

    public  Match afterMove(Instant now, Outcome outcome){
        return new Match(id, start, whitePlayer, blackPlayer, clock.afterMove(now), Optional.of(outcome));
    }

    public boolean isWhite(Player player){ return player.equals(whitePlayer); }

    public boolean isBlack(Player player){ return player.equals(blackPlayer); }

}
