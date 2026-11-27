package model.point;

import com.fasterxml.jackson.databind.node.ObjectNode;
import model.DataType;

/**
 * Predicted day-ahead market price and price spike probability for one interval.
 */
public final class DamPricePredictionPoint extends MarketPoint {
    private final Double predictedPriceEurMwh;
    private final Double spikeProbability;

    public DamPricePredictionPoint(final String date, final int intervalIndex,
                                   final Double predictedPriceEurMwh,
                                   final Double spikeProbability) {
        super(date, intervalIndex);
        this.predictedPriceEurMwh = predictedPriceEurMwh;
        this.spikeProbability = spikeProbability;
    }

    public Double getPredictedPriceEurMwh() {
        return predictedPriceEurMwh;
    }

    public Double getSpikeProbability() {
        return spikeProbability;
    }

    @Override
    public DataType getDataType() {
        return DataType.DAM_PRICE_PREDICTION;
    }

    @Override
    public void writeFields(final ObjectNode node) {
        node.put("predictedPriceEurMwh", predictedPriceEurMwh);
        node.put("spikeProbability", spikeProbability);
    }
}
