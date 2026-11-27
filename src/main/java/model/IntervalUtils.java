package model;

/**
 * Helper methods for converting between interval text and interval index.
 * Index 1 is "00:00 - 00:15", index 96 is "23:45 - 00:00".
 */
public final class IntervalUtils {
    public static final int MINUTES_PER_INTERVAL = 15;
    public static final int MINUTES_PER_HOUR = 60;
    public static final int MINUTES_PER_DAY = 24 * MINUTES_PER_HOUR;

    private IntervalUtils() {
    }

    /**
     * Converts an interval such as "00:15-00:30" (or "00:15 - 00:30") to its index.
     *
     * @param interval the interval text
     * @return the index of the interval, between 1 and 96
     */
    public static int intervalToIndex(final String interval) {
        String start = interval.split("-")[0].trim();
        String[] parts = start.split(":");
        int hours = Integer.parseInt(parts[0]);
        int minutes = Integer.parseInt(parts[1]);
        int totalMinutes = hours * MINUTES_PER_HOUR + minutes;
        return totalMinutes / MINUTES_PER_INTERVAL + 1;
    }

    /**
     * Converts an index to the interval text used in the output, e.g. "00:15 - 00:30".
     *
     * @param index the index of the interval, between 1 and 96
     * @return the interval text
     */
    public static String indexToInterval(final int index) {
        int startMinutes = (index - 1) * MINUTES_PER_INTERVAL;
        int endMinutes = (index * MINUTES_PER_INTERVAL) % MINUTES_PER_DAY;
        return formatTime(startMinutes) + " - " + formatTime(endMinutes);
    }

    /**
     * Formats a number of minutes since midnight as "HH:mm".
     *
     * @param minutes minutes since midnight
     * @return the time as text
     */
    public static String formatTime(final int minutes) {
        int hours = minutes / MINUTES_PER_HOUR;
        int mins = minutes % MINUTES_PER_HOUR;
        return String.format("%02d:%02d", hours, mins);
    }
}
