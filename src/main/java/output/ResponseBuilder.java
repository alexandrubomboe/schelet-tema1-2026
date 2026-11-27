package output;

import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import command.Command;
import model.point.MarketPoint;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Builds the JSON objects written to the output file.
 * All the output formats are kept in one place.
 */
public final class ResponseBuilder {
    private static final JsonNodeFactory FACTORY = JsonNodeFactory.instance;
    private static final String NOT_AVAILABLE = "Data is not yet available. Try again later.";
    private static final String ACCESS_DENIED =
            "Access denied: DAM_PRICE_PREDICTION requires PREMIUM subscription.";

    private ResponseBuilder() {
    }

    /**
     * Warning for a point rejected by import or patch.
     *
     * @param command the command that brought the point
     * @param point the rejected point
     * @param message the validation message
     * @return the JSON object
     */
    public static ObjectNode validationWarning(final Command command, final MarketPoint point,
                                               final String message) {
        ObjectNode node = FACTORY.objectNode();
        node.put("command", command.getName());
        node.put("timestamp", command.getTimestamp());
        node.put("status", "WARNING");
        node.put("id", point.getDataType().name());
        node.put("date", point.getDate());
        node.put("interval", point.getInterval());
        node.put("intervalIndex", point.getIntervalIndex());
        node.put("message", message);
        return node;
    }

    /**
     * Successful get. The points are grouped by day.
     *
     * @param command the get command
     * @param from start of the requested period
     * @param to end of the requested period
     * @param points the found points, in chronological order
     * @return the JSON object
     */
    public static ObjectNode getSuccess(final Command command, final LocalDateTime from,
                                        final LocalDateTime to,
                                        final List<MarketPoint> points) {
        ObjectNode node = createGetHeader(command, "SUCCESS", from, to);
        ArrayNode days = node.putArray("data");

        String currentDate = null;
        ArrayNode currentDayPoints = null;
        for (MarketPoint point : points) {
            if (!point.getDate().equals(currentDate)) {
                currentDate = point.getDate();
                ObjectNode day = days.addObject();
                day.put("id", point.getDataType().name());
                day.put("date", currentDate);
                currentDayPoints = day.putArray("data");
            }
            ObjectNode pointNode = currentDayPoints.addObject();
            pointNode.put("interval", point.getInterval());
            pointNode.put("intervalIndex", point.getIntervalIndex());
            point.writeFields(pointNode);
        }
        return node;
    }

    /**
     * Get for a period where no data is available.
     *
     * @param command the get command
     * @param from start of the requested period
     * @param to end of the requested period
     * @return the JSON object
     */
    public static ObjectNode getWarning(final Command command, final LocalDateTime from,
                                        final LocalDateTime to) {
        ObjectNode node = createGetHeader(command, "WARNING", from, to);
        node.putNull("data");
        node.put("message", NOT_AVAILABLE);
        return node;
    }

    /**
     * Get refused because a FREE client asked for PREMIUM data.
     *
     * @param command the get command
     * @param from start of the requested period
     * @param to end of the requested period
     * @return the JSON object (without a "data" field)
     */
    public static ObjectNode getError(final Command command, final LocalDateTime from,
                                      final LocalDateTime to) {
        ObjectNode node = createGetHeader(command, "ERROR", from, to);
        node.put("message", ACCESS_DENIED);
        return node;
    }

    private static ObjectNode createGetHeader(final Command command, final String status,
                                              final LocalDateTime from,
                                              final LocalDateTime to) {
        ObjectNode node = FACTORY.objectNode();
        node.put("command", command.getName());
        node.put("timestamp", command.getTimestamp());
        node.put("status", status);
        node.put("from", timeToText(from));
        node.put("to", timeToText(to));
        return node;
    }

    private static String timeToText(final LocalDateTime time) {
        if (time == null) {
            return null;
        }
        return time.toString();
    }
}
