package command;

import com.fasterxml.jackson.databind.node.ArrayNode;
import fileio.CommandInput;
import simulation.MarketPlatform;

import java.io.IOException;

/**
 * Data published at the end of a 15-minute interval.
 * It is stored only while the automatic import is active.
 */
public final class ImportCommand extends DataCommand {

    public ImportCommand(final CommandInput input) {
        super(input);
    }

    @Override
    public void execute(final MarketPlatform platform, final ArrayNode output)
            throws IOException {
        if (platform.getClock().isImportActive()) {
            savePoints(platform, output);
        }
    }
}
