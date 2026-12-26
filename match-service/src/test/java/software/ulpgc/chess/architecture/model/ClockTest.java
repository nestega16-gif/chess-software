package software.ulpgc.chess.architecture.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Clock")
class ClockTest {

    private final Instant start = Instant.parse("2026-12-26T17:00:00Z");
    private final Clock clock = Clock.initial(start, Duration.ofMinutes(5));

    @Test
    @DisplayName("el tiempo se agota justo al llegar a cero, no antes")
    void runs_out_at_zero() {
        assertFalse(clock.isOutOfTime(start.plusSeconds(299)));
        assertTrue(clock.isOutOfTime(start.plusSeconds(300)));
    }

    @Test
    @DisplayName("solo cuenta el tiempo de quien tiene el turno")
    void only_active_player() {
        Clock blackTurn = clock.afterMove(start.plusSeconds(290));

        assertFalse(blackTurn.isOutOfTime(start.plusSeconds(400)));
        assertTrue(blackTurn.isOutOfTime(start.plusSeconds(590)));
    }

    @Test
    @DisplayName("el tiempo gastado en turnos anteriores también cuenta")
    void accumulates_previous_turns() {
        Clock whiteAgain = clock.afterMove(start.plusSeconds(290)).afterMove(start.plusSeconds(300));

        assertFalse(whiteAgain.isOutOfTime(start.plusSeconds(309)));
        assertTrue(whiteAgain.isOutOfTime(start.plusSeconds(310)));
    }
}
