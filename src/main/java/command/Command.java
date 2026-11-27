package command;

import com.fasterxml.jackson.databind.node.ArrayNode;
import fileio.CommandInput;
import simulation.MarketPlatform;

import java.io.IOException;

/**
 * A command read from the input file. Each command type has its own subclass.
 */
public abstract class Command {
    private final String name;
    private final String timestamp;

    protected Command(final CommandInput input) {
        this.name = input.getCommand();
        this.timestamp = input.getTimestamp();
    }

    /**
     * @return the name of the command, e.g. "import"
     */
    public final String getName() {
        return name;
    }

    /**
     * @return the time when the command arrives, as "yyyy-MM-ddTHH:mm"
     */
    public final String getTimestamp() {
        return timestamp;
    }

    /**
     * Runs the command. Commands that produce a response add it to the output.
     *
     * @param platform the platform (repository and clock)
     * @param output the list where responses are added
     * @throws IOException if a template file cannot be read
     */
    public abstract void execute(MarketPlatform platform, ArrayNode output)
            throws IOException;
}
