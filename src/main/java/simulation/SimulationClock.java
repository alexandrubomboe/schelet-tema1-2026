package simulation;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * The internal clock of the simulation. One tick is one simulated minute.
 * The clock moves forward every time a command arrives, to the command's timestamp.
 */
public final class SimulationClock {
    private LocalDateTime currentTime;
    private long ticks;
    private boolean importActive;

    /**
     * Moves the clock to the timestamp of a new command and counts the ticks passed.
     *
     * @param timestamp the new time, as "yyyy-MM-ddTHH:mm"
     */
    public void advanceTo(final String timestamp) {
        LocalDateTime newTime = LocalDateTime.parse(timestamp);
        if (currentTime != null) {
            ticks += Duration.between(currentTime, newTime).toMinutes();
        }
        currentTime = newTime;
    }

    /**
     * Turns the automatic import on.
     */
    public void startImport() {
        importActive = true;
    }

    /**
     * Turns the automatic import off. The clock keeps running.
     */
    public void stopImport() {
        importActive = false;
    }

    public boolean isImportActive() {
        return importActive;
    }

    public LocalDateTime getCurrentTime() {
        return currentTime;
    }

    public long getTicks() {
        return ticks;
    }
}
