package command;

import com.fasterxml.jackson.databind.node.ArrayNode;
import fileio.CommandInput;
import model.DataType;
import simulation.MarketPlatform;

import java.io.IOException;

/**
 * Turns the automatic import on and prepares the documents of the current day.
 */
public final class StartImportCommand extends Command {

    public StartImportCommand(final CommandInput input) {
        super(input);
    }

    @Override
    public void execute(final MarketPlatform platform, final ArrayNode output)
            throws IOException {
        platform.getClock().startImport();

        String today = platform.getClock().getCurrentTime().toLocalDate().toString();
        for (DataType type : DataType.values()) {
            platform.getRepository().getOrCreateDocument(type, today);
        }
    }
}
