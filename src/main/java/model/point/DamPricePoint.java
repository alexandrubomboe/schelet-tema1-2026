package model.point;

import com.fasterxml.jackson.databind.node.ObjectNode;
import model.DataType;

/**
 * Day-ahead market closing price for one interval.
 */
public final class DamPricePoint extends MarketPoint {
    private final Double priceAmount;

    public DamPricePoint(final String date, final int intervalIndex,
                         final Double priceAmount) {
        super(date, intervalIndex);
        this.priceAmount = priceAmount;
    }

    public Double getPriceAmount() {
        return priceAmount;
    }

    @Override
    public DataType getDataType() {
        return DataType.DAM_PRICE;
    }

    @Override
    public void writeFields(final ObjectNode node) {
        node.put("priceAmount", priceAmount);
    }
}
