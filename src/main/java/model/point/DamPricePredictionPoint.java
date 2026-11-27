package model.point;

import com.fasterxml.jackson.databind.node.ObjectNode;
import model.DailyDocument;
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
    public String validate(final DailyDocument document) {
        if (predictedPriceEurMwh == null) {
            return "PredictedPriceEurMwh is null; interval skipped.";
        }
        if (predictedPriceEurMwh < MarketLimits.MIN_PRICE
                || predictedPriceEurMwh > MarketLimits.MAX_PRICE) {
            return "PredictedPriceEurMwh " + predictedPriceEurMwh
                    + " is outside the market range [-500, 4000] EUR/MWh; interval skipped.";
        }
        if (spikeProbability == null) {
            return "SpikeProbability is null; interval skipped.";
        }
        if (spikeProbability < 0.0 || spikeProbability > 1.0) {
            return "SpikeProbability " + spikeProbability
                    + " is outside the valid range [0.0, 1.0]; interval skipped.";
        }
        return null;
    }

    @Override
    public void writeFields(final ObjectNode node) {
        node.put("predictedPriceEurMwh", predictedPriceEurMwh);
        node.put("spikeProbability", spikeProbability);
    }
}
