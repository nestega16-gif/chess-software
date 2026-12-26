package software.ulpgc.chess.architecture.model;




import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

public record Match(String id, Instant start, Player whitePlayer, Player blackPlayer, Clock clock, Optional<Color> agreementOffer, Optional<Outcome> outcome) {
    public static Match initial(String id, Instant start, Player whitePlayer, Player blackPlayer, Duration duration) {
        return new Match(id, start, whitePlayer, blackPlayer, Clock.initial(start, duration), Optional.empty(), Optional.empty());
    }

    public Match afterMove(Instant now){
        return new Match(id, start, whitePlayer, blackPlayer, clock.afterMove(now), offerAfterMove(), Optional.empty());
    }

    private Optional<Color> offerAfterMove() {
        return agreementOffer.filter(color -> color == clock.activeColor());
    }

    public Match withAgreementOfferFrom(Color color) {
        return new Match(id, start, whitePlayer, blackPlayer, clock, Optional.of(color), outcome);
    }

    public Match withoutAgreementOffer() {
        return new Match(id, start, whitePlayer, blackPlayer, clock, Optional.empty(), outcome);
    }

    public  Match finishedWith(Outcome outcome){
        return new Match(id, start, whitePlayer, blackPlayer, clock, Optional.empty(), Optional.of(outcome));
    }

    public Color colorOf(Player player) { return isWhite(player) ? Color.White : Color.Black; }

    public boolean isPlayedBy(Player player) { return isWhite(player) || isBlack(player); }

    public boolean isWhite(Player player){ return player.equals(whitePlayer); }

    public boolean isBlack(Player player){ return player.equals(blackPlayer); }

    public boolean hasAgreementOffer() { return agreementOffer.isPresent(); }

    public boolean hasAgreementOfferFrom(Color color) { return agreementOffer.filter(offerer -> offerer == color).isPresent(); }

    public boolean hasEnded() { return outcome.isPresent(); }

    public Optional<Color> winner() { return outcome.flatMap(Outcome::winner); }

    public boolean isDraw() { return outcome.map(Outcome::isDraw).orElse(false); }
}
