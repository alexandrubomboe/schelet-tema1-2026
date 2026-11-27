package command;

import com.fasterxml.jackson.databind.node.ArrayNode;
import fileio.CommandInput;
import simulation.MarketPlatform;

/**
 * Turns the automatic import off. Get and patch keep working.
 */
public final class StopImportCommand extends Command {

    public StopImportCommand(final CommandInput input) {
        super(input);
    }

    @Override
    public void execute(final MarketPlatform platform, final ArrayNode output) {
        platform.getClock().stopImport();
    }
}
