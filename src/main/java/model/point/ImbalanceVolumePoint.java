package model.point;

import com.fasterxml.jackson.databind.node.ObjectNode;
import model.DailyDocument;
import model.DataType;

/**
 * Physical energy volumes of positive and negative imbalances in one interval.
 */
public final class ImbalanceVolumePoint extends MarketPoint {
    private final Double positiveImbalanceVol;
    private final Double negativeImbalanceVol;

    public ImbalanceVolumePoint(final String date, final int intervalIndex,
                                final Double positiveImbalanceVol,
                                final Double negativeImbalanceVol) {
        super(date, intervalIndex);
        this.positiveImbalanceVol = positiveImbalanceVol;
        this.negativeImbalanceVol = negativeImbalanceVol;
    }

    public Double getPositiveImbalanceVol() {
        return positiveImbalanceVol;
    }

    public Double getNegativeImbalanceVol() {
        return negativeImbalanceVol;
    }

    @Override
    public DataType getDataType() {
        return DataType.IMBALANCE_VOLUME;
    }

    @Override
    public String validate(final DailyDocument document) {
        if (positiveImbalanceVol == null) {
            return "PositiveImbalanceVol is null; interval skipped.";
        }
        if (positiveImbalanceVol < 0) {
            return "PositiveImbalanceVol " + positiveImbalanceVol
                    + " is below the minimum allowed value 0; interval skipped.";
        }
        if (negativeImbalanceVol == null) {
            return "NegativeImbalanceVol is null; interval skipped.";
        }
        if (negativeImbalanceVol < 0) {
            return "NegativeImbalanceVol " + negativeImbalanceVol
                    + " is below the minimum allowed value 0; interval skipped.";
        }
        return null;
    }

    @Override
    public void writeFields(final ObjectNode node) {
        node.put("positiveImbalanceVol", positiveImbalanceVol);
        node.put("negativeImbalanceVol", negativeImbalanceVol);
    }
}
