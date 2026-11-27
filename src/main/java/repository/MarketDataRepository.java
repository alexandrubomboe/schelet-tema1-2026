package repository;

import model.DailyDocument;
import model.DataType;
import model.TemplateLoader;
import model.point.MarketPoint;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Keeps all the daily documents in memory.
 * There is at most one document for each (data type, day) pair.
 */
public final class MarketDataRepository {
    private final List<DailyDocument> documents = new ArrayList<>();

    /**
     * Finds the document of a data type for a given day.
     *
     * @param dataType the data type
     * @param date the day, as "yyyy-MM-dd"
     * @return the document, or null if nothing was stored for that day yet
     */
    public DailyDocument findDocument(final DataType dataType, final String date) {
        for (DailyDocument document : documents) {
            if (document.getDataType() == dataType && document.getDate().equals(date)) {
                return document;
            }
        }
        return null;
    }

    /**
     * Returns the document of a day, creating it from the template if needed.
     *
     * @param dataType the data type
     * @param date the day, as "yyyy-MM-dd"
     * @return the existing or the newly created document
     * @throws IOException if the template file cannot be read
     */
    public DailyDocument getOrCreateDocument(final DataType dataType,
                                             final String date) throws IOException {
        DailyDocument document = findDocument(dataType, date);
        if (document == null) {
            document = TemplateLoader.createDocument(dataType, date);
            documents.add(document);
        }
        return document;
    }

    /**
     * INSERT, used by import: the newly published value replaces the slot.
     * If the value is invalid, the slot is left empty (the old value is dropped).
     *
     * @param point the point to store
     * @return null if the point was stored, otherwise the warning message
     * @throws IOException if the template file cannot be read
     */
    public String insert(final MarketPoint point) throws IOException {
        DailyDocument document = getOrCreateDocument(point.getDataType(), point.getDate());
        String warning = point.validate(document);
        if (warning == null) {
            document.setPoint(point);
        } else {
            document.clearPoint(point.getIntervalIndex());
        }
        return warning;
    }

    /**
     * UPDATE, used by patch: a correction is applied only if it is valid.
     * If the correction is invalid, the slot keeps its old value.
     *
     * @param point the point to store
     * @return null if the point was stored, otherwise the warning message
     * @throws IOException if the template file cannot be read
     */
    public String update(final MarketPoint point) throws IOException {
        DailyDocument document = getOrCreateDocument(point.getDataType(), point.getDate());
        String warning = point.validate(document);
        if (warning == null) {
            document.setPoint(point);
        }
        return warning;
    }

    /**
     * Finds the most recent interval (by date and time) that has data.
     *
     * @param dataType the data type
     * @return the latest stored point, or null if there is no data at all
     */
    public MarketPoint findLatestPoint(final DataType dataType) {
        MarketPoint latest = null;
        for (DailyDocument document : documents) {
            if (document.getDataType() != dataType) {
                continue;
            }
            for (int i = 1; i <= DailyDocument.INTERVALS_PER_DAY; i++) {
                MarketPoint point = document.getPoint(i);
                if (point != null && (latest == null
                        || point.getStartTime().isAfter(latest.getStartTime()))) {
                    latest = point;
                }
            }
        }
        return latest;
    }

    /**
     * Returns the stored point of one interval.
     *
     * @param dataType the data type
     * @param date the day, as "yyyy-MM-dd"
     * @param intervalIndex the index of the interval, between 1 and 96
     * @return the point, or null if there is no data for that interval
     */
    public MarketPoint getPoint(final DataType dataType, final String date,
                                final int intervalIndex) {
        DailyDocument document = findDocument(dataType, date);
        if (document == null) {
            return null;
        }
        return document.getPoint(intervalIndex);
    }
}
