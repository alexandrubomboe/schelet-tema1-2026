package model.point;

/**
 * The legal and technical limits used when validating market data.
 */
public final class MarketLimits {
    public static final double MIN_PRICE = -500;
    public static final double MAX_PRICE = 4000;
    public static final double MAX_IMBALANCE_PRICE = 15000;
    public static final double MAX_LOAD_CHANGE = 10000;

    private MarketLimits() {
    }
}
