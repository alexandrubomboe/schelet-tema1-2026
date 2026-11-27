package model.point;

import fileio.MarketDataInput;
import model.DataType;
import model.IntervalUtils;

/**
 * Builds the right MarketPoint subclass from one entry of the input file.
 */
public final class PointFactory {

    private PointFactory() {
    }

    /**
     * Creates a point based on the "id" field of the input entry.
     *
     * @param input the entry read from the input file
     * @return the created point
     */
    public static MarketPoint createPoint(final MarketDataInput input) {
        DataType type = DataType.valueOf(input.id());
        String date = input.date();
        int index = IntervalUtils.intervalToIndex(input.interval());

        switch (type) {
            case DAM_PRICE:
                return new DamPricePoint(date, index, input.priceAmount());
            case DAM_PRICE_PREDICTION:
                return new DamPricePredictionPoint(date, index,
                        input.predictedPriceEurMwh(), input.spikeProbability());
            case GRID_LOAD:
                return new GridLoadPoint(date, index,
                        toDouble(input), input.reservesRequiredMW());
            case GRID_LOAD_PREDICTION:
                return new GridLoadPredictionPoint(date, index,
                        toDouble(input), input.reservesRequiredMW());
            case IMBALANCE_PRICE:
                return new ImbalancePricePoint(date, index,
                        input.positiveImbalancePrice(), input.negativeImbalancePrice());
            case IMBALANCE_VOLUME:
                return new ImbalanceVolumePoint(date, index,
                        input.positiveImbalanceVol(), input.negativeImbalanceVol());
            default:
                return null;
        }
    }

    /**
     * The skeleton reads "quantity" as a BigDecimal; we keep it as a Double like
     * the other values (the reference output prints it as 16000.0, not 16000).
     */
    private static Double toDouble(final MarketDataInput input) {
        if (input.quantity() == null) {
            return null;
        }
        return input.quantity().doubleValue();
    }
}
