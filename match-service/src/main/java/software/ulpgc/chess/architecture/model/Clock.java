package software.ulpgc.chess.architecture.model;

import java.time.Duration;
import java.time.Instant;

public record Clock(Duration white, Duration black, Color activeColor, Instant startOfTurn) {

    public static Clock initial(Instant start, Duration duration) {
        return new Clock(duration, duration, Color.White, start);
    }

    public Clock afterMove(Instant now){
        return isWhiteTurn() ? nextInWhiteTurn(now) : nextInBlackTurn(now);
    }

    private Clock nextInWhiteTurn(Instant now) {
        return new Clock(white.minus(elapsedTime(now)) ,black, Color.Black, now);
    }

    private Clock nextInBlackTurn(Instant now) {
        return new Clock(white, black.minus(elapsedTime(now)), Color.White, now);
    }

    public boolean isOutOfTime(Instant now) { return remainingTime().compareTo(elapsedTime(now)) <= 0; }

    private Duration remainingTime() { return isWhiteTurn() ? white : black; }

    public Duration elapsedTime(Instant now) { return Duration.between(startOfTurn, now); }

    public boolean isWhiteTurn() { return activeColor == Color.White; }

     public boolean isBlackTurn() { return activeColor == Color.Black; }

}
