package model;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;

/**
 * Creates empty daily documents using the files from the "template" folder.
 */
public final class TemplateLoader {
    private static final String TEMPLATE_FOLDER = "template/";

    private TemplateLoader() {
    }

    /**
     * Reads the template of a data type and creates an empty document for a day.
     *
     * @param dataType the data type of the document
     * @param date the day of the document, as "yyyy-MM-dd"
     * @return a new document with all 96 slots empty
     * @throws IOException if the template file cannot be read
     */
    public static DailyDocument createDocument(final DataType dataType,
                                               final String date) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        File file = new File(TEMPLATE_FOLDER + dataType.getTemplateFile());
        JsonNode template = mapper.readTree(file);

        String biddingZoneDomain = template.get("biddingZoneDomain").asText();
        String resolution = template.get("resolution").asText();
        return new DailyDocument(dataType, date, biddingZoneDomain, resolution);
    }
}
