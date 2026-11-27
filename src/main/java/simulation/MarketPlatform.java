package simulation;

import com.fasterxml.jackson.databind.node.ArrayNode;
import command.Command;
import repository.MarketDataRepository;

import java.io.IOException;

/**
 * Puts together everything a command needs: the data repository and the clock.
 */
public final class MarketPlatform {
    private final MarketDataRepository repository = new MarketDataRepository();
    private final SimulationClock clock = new SimulationClock();

    public MarketDataRepository getRepository() {
        return repository;
    }

    public SimulationClock getClock() {
        return clock;
    }

    /**
     * Moves the clock to the command's timestamp and then executes the command.
     *
     * @param command the command to run
     * @param output the list where responses are added
     * @throws IOException if a template file cannot be read
     */
    public void run(final Command command, final ArrayNode output) throws IOException {
        clock.advanceTo(command.getTimestamp());
        command.execute(this, output);
    }
}
