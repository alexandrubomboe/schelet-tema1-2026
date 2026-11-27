package model;

/**
 * The six kinds of market data handled by the platform.
 * Each type knows which template file describes its daily document.
 */
public enum DataType {
    DAM_PRICE("dam_prices.json"),
    DAM_PRICE_PREDICTION("dam_prices_prediction.json"),
    GRID_LOAD("grid_load.json"),
    GRID_LOAD_PREDICTION("grid_load_prediction.json"),
    IMBALANCE_PRICE("imbalance_prices.json"),
    IMBALANCE_VOLUME("imbalance_volumes.json");

    private final String templateFile;

    DataType(final String templateFile) {
        this.templateFile = templateFile;
    }

    /**
     * @return the name of the template file for this data type
     */
    public String getTemplateFile() {
        return templateFile;
    }

    /**
     * Only DAM price predictions are reserved for PREMIUM clients.
     *
     * @return true if the data type requires a PREMIUM subscription
     */
    public boolean isPremiumOnly() {
        return this == DAM_PRICE_PREDICTION;
    }
}
