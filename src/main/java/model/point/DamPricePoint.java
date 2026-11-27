package model.point;

import com.fasterxml.jackson.databind.node.ObjectNode;
import model.DailyDocument;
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
    public String validate(final DailyDocument document) {
        if (priceAmount == null) {
            return "PriceAmount is null; interval skipped.";
        }
        if (priceAmount < MarketLimits.MIN_PRICE || priceAmount > MarketLimits.MAX_PRICE) {
            return "PriceAmount " + priceAmount
                    + " is outside the market range [-500, 4000] EUR/MWh; interval skipped.";
        }
        return null;
    }

    @Override
    public void writeFields(final ObjectNode node) {
        node.put("priceAmount", priceAmount);
    }
}
