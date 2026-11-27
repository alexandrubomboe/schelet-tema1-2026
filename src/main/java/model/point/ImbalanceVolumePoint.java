package model.point;

import com.fasterxml.jackson.databind.node.ObjectNode;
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
    public void writeFields(final ObjectNode node) {
        node.put("positiveImbalanceVol", positiveImbalanceVol);
        node.put("negativeImbalanceVol", negativeImbalanceVol);
    }
}
