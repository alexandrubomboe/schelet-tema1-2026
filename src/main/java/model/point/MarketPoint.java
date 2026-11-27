package model.point;

import com.fasterxml.jackson.databind.node.ObjectNode;
import model.DailyDocument;
import model.DataType;
import model.IntervalUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * One 15-minute interval of market data.
 * Every data type has its own subclass with its own measured values.
 */
public abstract class MarketPoint {
    private final String date;
    private final int intervalIndex;

    protected MarketPoint(final String date, final int intervalIndex) {
        this.date = date;
        this.intervalIndex = intervalIndex;
    }

    /**
     * @return the day of the point, as "yyyy-MM-dd"
     */
    public final String getDate() {
        return date;
    }

    /**
     * @return the index of the interval, between 1 and 96
     */
    public final int getIntervalIndex() {
        return intervalIndex;
    }

    /**
     * @return the interval as text, e.g. "00:00 - 00:15"
     */
    public final String getInterval() {
        return IntervalUtils.indexToInterval(intervalIndex);
    }

    /**
     * @return the moment when the interval starts, e.g. 2025-10-15T00:15
     */
    public final LocalDateTime getStartTime() {
        LocalDateTime midnight = LocalDate.parse(date).atStartOfDay();
        return midnight.plusMinutes((intervalIndex - 1) * IntervalUtils.MINUTES_PER_INTERVAL);
    }

    /**
     * @return the data type this point belongs to
     */
    public abstract DataType getDataType();

    /**
     * Checks the business rules of this data type.
     *
     * @param document the document of the same day, in case the rule needs
     *                 the points that are already stored (only GRID_LOAD does)
     * @return null if the point is valid, otherwise the warning message
     */
    public abstract String validate(DailyDocument document);

    /**
     * Adds the values specific to this data type to an output JSON object.
     *
     * @param node the JSON object to write into
     */
    public abstract void writeFields(ObjectNode node);
}
