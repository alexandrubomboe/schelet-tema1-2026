package model.point;

import com.fasterxml.jackson.databind.node.ObjectNode;
import model.DailyDocument;
import model.DataType;

/**
 * Measured national consumption for one interval.
 */
public final class GridLoadPoint extends MarketPoint {
    private final Double quantity;
    private final Double reservesRequiredMW;

    public GridLoadPoint(final String date, final int intervalIndex,
                         final Double quantity, final Double reservesRequiredMW) {
        super(date, intervalIndex);
        this.quantity = quantity;
        this.reservesRequiredMW = reservesRequiredMW;
    }

    public Double getQuantity() {
        return quantity;
    }

    public Double getReservesRequiredMW() {
        return reservesRequiredMW;
    }

    @Override
    public DataType getDataType() {
        return DataType.GRID_LOAD;
    }

    /**
     * Besides the usual checks, the consumption cannot jump by more than
     * 10000 MW compared with the closest earlier interval already stored that day.
     */
    @Override
    public String validate(final DailyDocument document) {
        if (quantity == null) {
            return "Quantity is null; interval skipped.";
        }
        if (quantity < 0) {
            return "Quantity " + quantity
                    + " is below the minimum allowed value 0; interval skipped.";
        }
        GridLoadPoint previous = (GridLoadPoint) document.findPreviousPoint(getIntervalIndex());
        if (previous != null) {
            double change = Math.abs(quantity - previous.getQuantity());
            if (change > MarketLimits.MAX_LOAD_CHANGE) {
                return "Quantity change exceeds 10000 MW compared with the previous interval;"
                        + " interval skipped.";
            }
        }
        return null;
    }

    @Override
    public void writeFields(final ObjectNode node) {
        node.put("quantity", quantity);
    }
}
