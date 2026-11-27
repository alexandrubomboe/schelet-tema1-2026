package command;

import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fileio.CommandInput;
import fileio.MarketDataInput;
import model.point.MarketPoint;
import model.point.PointFactory;
import simulation.MarketPlatform;

import java.io.IOException;
import java.util.List;

/**
 * Common code for the commands that bring data into the repository (import and patch).
 * Valid points are saved; every invalid point produces a WARNING in the output.
 */
public abstract class DataCommand extends Command {
    private final List<MarketDataInput> data;

    protected DataCommand(final CommandInput input) {
        super(input);
        this.data = input.getParameters().getData();
    }

    /**
     * Saves every point from the command and writes a warning for each rejected one.
     *
     * @param platform the platform (repository and clock)
     * @param output the list where warnings are added
     * @throws IOException if a template file cannot be read
     */
    protected final void savePoints(final MarketPlatform platform, final ArrayNode output)
            throws IOException {
        for (MarketDataInput entry : data) {
            MarketPoint point = PointFactory.createPoint(entry);
            String warning = platform.getRepository().save(point);
            if (warning != null) {
                output.add(createWarning(output, point, warning));
            }
        }
    }

    private ObjectNode createWarning(final ArrayNode output, final MarketPoint point,
                                     final String message) {
        ObjectNode node = output.objectNode();
        node.put("command", getName());
        node.put("timestamp", getTimestamp());
        node.put("status", "WARNING");
        node.put("id", point.getDataType().name());
        node.put("date", point.getDate());
        node.put("interval", point.getInterval());
        node.put("intervalIndex", point.getIntervalIndex());
        node.put("message", message);
        return node;
    }
}
