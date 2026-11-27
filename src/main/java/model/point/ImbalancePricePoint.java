package model.point;

import com.fasterxml.jackson.databind.node.ObjectNode;
import model.DataType;

/**
 * Settlement prices for positive and negative imbalances in one interval.
 */
public final class ImbalancePricePoint extends MarketPoint {
    private final Double positiveImbalancePrice;
    private final Double negativeImbalancePrice;

    public ImbalancePricePoint(final String date, final int intervalIndex,
                               final Double positiveImbalancePrice,
                               final Double negativeImbalancePrice) {
        super(date, intervalIndex);
        this.positiveImbalancePrice = positiveImbalancePrice;
        this.negativeImbalancePrice = negativeImbalancePrice;
    }

    public Double getPositiveImbalancePrice() {
        return positiveImbalancePrice;
    }

    public Double getNegativeImbalancePrice() {
        return negativeImbalancePrice;
    }

    @Override
    public DataType getDataType() {
        return DataType.IMBALANCE_PRICE;
    }

    @Override
    public void writeFields(final ObjectNode node) {
        node.put("positiveImbalancePrice", positiveImbalancePrice);
        node.put("negativeImbalancePrice", negativeImbalancePrice);
    }
}
