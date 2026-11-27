package model;

import model.point.MarketPoint;

/**
 * The document of one data type for one day.
 * It holds the metadata from the template and 96 slots, one per interval.
 * An empty slot (null) means the data for that interval is not available yet.
 */
public final class DailyDocument {
    public static final int INTERVALS_PER_DAY = 96;

    private final DataType dataType;
    private final String date;
    private final String biddingZoneDomain;
    private final String resolution;
    private final String periodStart;
    private final String periodEnd;
    private final MarketPoint[] points = new MarketPoint[INTERVALS_PER_DAY];

    public DailyDocument(final DataType dataType, final String date,
                         final String biddingZoneDomain, final String resolution) {
        this.dataType = dataType;
        this.date = date;
        this.biddingZoneDomain = biddingZoneDomain;
        this.resolution = resolution;
        this.periodStart = date + "T00:00";
        this.periodEnd = date + "T23:59";
    }

    public DataType getDataType() {
        return dataType;
    }

    public String getDate() {
        return date;
    }

    public String getBiddingZoneDomain() {
        return biddingZoneDomain;
    }

    public String getResolution() {
        return resolution;
    }

    public String getPeriodStart() {
        return periodStart;
    }

    public String getPeriodEnd() {
        return periodEnd;
    }

    /**
     * @param intervalIndex the index of the interval, between 1 and 96
     * @return the stored point, or null if the interval is still empty
     */
    public MarketPoint getPoint(final int intervalIndex) {
        return points[intervalIndex - 1];
    }

    /**
     * Searches backwards for the closest earlier interval that has data.
     *
     * @param intervalIndex the index we start from (this one is not included)
     * @return the closest earlier stored point, or null if there is none
     */
    public MarketPoint findPreviousPoint(final int intervalIndex) {
        for (int i = intervalIndex - 1; i >= 1; i--) {
            if (getPoint(i) != null) {
                return getPoint(i);
            }
        }
        return null;
    }

    /**
     * Stores a point in its slot, replacing whatever was there before.
     *
     * @param point the point to store
     */
    public void setPoint(final MarketPoint point) {
        points[point.getIntervalIndex() - 1] = point;
    }

    /**
     * Empties a slot, so the interval has no data anymore.
     *
     * @param intervalIndex the index of the interval, between 1 and 96
     */
    public void clearPoint(final int intervalIndex) {
        points[intervalIndex - 1] = null;
    }
}
