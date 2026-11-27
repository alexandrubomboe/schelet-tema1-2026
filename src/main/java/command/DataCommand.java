package command;

import com.fasterxml.jackson.databind.node.ArrayNode;
import fileio.CommandInput;
import fileio.MarketDataInput;
import model.point.MarketPoint;
import model.point.PointFactory;
import output.ResponseBuilder;
import repository.MarketDataRepository;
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
            String warning = store(platform.getRepository(), point);
            if (warning != null) {
                output.add(ResponseBuilder.validationWarning(this, point, warning));
            }
        }
    }

    /**
     * Puts one point in the repository. Import and patch do this differently.
     *
     * @param repository the data repository
     * @param point the point to store
     * @return null if the point was stored, otherwise the warning message
     * @throws IOException if a template file cannot be read
     */
    protected abstract String store(MarketDataRepository repository, MarketPoint point)
            throws IOException;
}
