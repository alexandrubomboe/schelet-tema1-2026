package model.point;

import com.fasterxml.jackson.databind.node.ObjectNode;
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

    @Override
    public void writeFields(final ObjectNode node) {
        node.put("quantity", quantity);
    }
}
