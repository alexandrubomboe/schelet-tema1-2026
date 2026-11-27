package command;

import com.fasterxml.jackson.databind.node.ArrayNode;
import fileio.CommandInput;
import fileio.CommandParametersInput;
import model.DataType;
import model.IntervalUtils;
import model.point.MarketPoint;
import output.ResponseBuilder;
import repository.MarketDataRepository;
import simulation.MarketPlatform;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * A client asks for the data of one interval, of a period, or of the latest interval.
 * Works no matter if the automatic import is on or off.
 */
public final class GetCommand extends Command {
    private static final String LATEST = "LATEST";
    private static final String FREE = "FREE";

    private final String clientTier;
    private final DataType dataType;
    private final String target;
    private final String start;
    private final String end;

    public GetCommand(final CommandInput input) {
        super(input);
        CommandParametersInput parameters = input.getParameters();
        this.clientTier = parameters.getClientTier();
        this.dataType = DataType.valueOf(parameters.getDataType());
        this.target = parameters.getTarget();
        this.start = parameters.getStart();
        this.end = parameters.getEnd();
    }

    @Override
    public void execute(final MarketPlatform platform, final ArrayNode output) {
        MarketDataRepository repository = platform.getRepository();

        // 1. Find out which period is requested.
        LocalDateTime from;
        LocalDateTime to;
        if (target == null) {
            from = LocalDateTime.parse(start);
            to = LocalDateTime.parse(end);
        } else if (target.equals(LATEST)) {
            MarketPoint latest = repository.findLatestPoint(dataType);
            if (latest == null) {
                output.add(ResponseBuilder.getWarning(this, null, null));
                return;
            }
            from = latest.getStartTime();
            to = from.plusMinutes(IntervalUtils.MINUTES_PER_INTERVAL);
        } else {
            from = LocalDateTime.parse(target);
            to = from.plusMinutes(IntervalUtils.MINUTES_PER_INTERVAL);
        }

        // 2. Check the subscription.
        if (dataType.isPremiumOnly() && clientTier.equals(FREE)) {
            output.add(ResponseBuilder.getError(this, from, to));
            return;
        }

        // 3. Collect the available points and answer.
        List<MarketPoint> points = collectPoints(repository, from, to);
        if (points.isEmpty()) {
            output.add(ResponseBuilder.getWarning(this, from, to));
        } else {
            output.add(ResponseBuilder.getSuccess(this, from, to, points));
        }
    }

    /**
     * Walks through the period in 15-minute steps and keeps the intervals that have data.
     */
    private List<MarketPoint> collectPoints(final MarketDataRepository repository,
                                            final LocalDateTime from,
                                            final LocalDateTime to) {
        List<MarketPoint> points = new ArrayList<>();
        LocalDateTime time = from;
        while (time.isBefore(to)) {
            String date = time.toLocalDate().toString();
            int minutes = time.getHour() * IntervalUtils.MINUTES_PER_HOUR + time.getMinute();
            int index = minutes / IntervalUtils.MINUTES_PER_INTERVAL + 1;

            MarketPoint point = repository.getPoint(dataType, date, index);
            if (point != null) {
                points.add(point);
            }
            time = time.plusMinutes(IntervalUtils.MINUTES_PER_INTERVAL);
        }
        return points;
    }
}
