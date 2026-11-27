package command;

import com.fasterxml.jackson.databind.node.ArrayNode;
import fileio.CommandInput;
import model.point.MarketPoint;
import repository.MarketDataRepository;
import simulation.MarketPlatform;

import java.io.IOException;

/**
 * Corrects missing or wrong data for any interval.
 * Unlike import, it works even when the automatic import is stopped.
 */
public final class PatchCommand extends DataCommand {

    public PatchCommand(final CommandInput input) {
        super(input);
    }

    @Override
    public void execute(final MarketPlatform platform, final ArrayNode output)
            throws IOException {
        savePoints(platform, output);
    }

    @Override
    protected String store(final MarketDataRepository repository, final MarketPoint point)
            throws IOException {
        return repository.update(point);
    }
}
