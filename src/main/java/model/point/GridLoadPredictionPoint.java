package model.point;

import com.fasterxml.jackson.databind.node.ObjectNode;
import model.DailyDocument;
import model.DataType;

/**
 * Predicted national consumption for one interval.
 */
public final class GridLoadPredictionPoint extends MarketPoint {
    private final Double quantity;
    private final Double reservesRequiredMW;

    public GridLoadPredictionPoint(final String date, final int intervalIndex,
                                   final Double quantity,
                                   final Double reservesRequiredMW) {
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
        return DataType.GRID_LOAD_PREDICTION;
    }

    @Override
    public String validate(final DailyDocument document) {
        if (quantity == null) {
            return "Quantity is null; interval skipped.";
        }
        if (quantity < 0) {
            return "Quantity " + quantity
                    + " is below the minimum allowed value 0; interval skipped.";
        }
        if (reservesRequiredMW == null) {
            return "ReservesRequiredMW is null; interval skipped.";
        }
        if (reservesRequiredMW <= 0) {
            return "ReservesRequiredMW " + reservesRequiredMW
                    + " is not positive; interval skipped.";
        }
        return null;
    }

    @Override
    public void writeFields(final ObjectNode node) {
        node.put("quantity", quantity);
    }
}
