package data_access;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

import entity.Location;

/**
 * Reads the city list that ships with the app.
 * The file is tab separated: id, name, region, country, latitude, longitude,
 * population. Lines that start with # are comments, and rows that cannot be
 * read are skipped.
 */
public final class CityIndexLoader {

    private static final String RESOURCE = "/data/cities.tsv";
    private static final String ENCODING = "UTF-8";
    private static final int COLUMNS = 7;

    private CityIndexLoader() {
    }

    /**
     * Reads the city list from the application.
     * @return the index
     */
    public static CityIndex load() {
        try (InputStream stream = CityIndexLoader.class.getResourceAsStream(RESOURCE)) {
            if (stream == null) {
                throw new IllegalStateException("The city list is missing: " + RESOURCE);
            }
            return load(stream);
        }
        catch (IOException problem) {
            throw new IllegalStateException("Could not read the city list", problem);
        }
    }

    /**
     * Reads a city list from a stream.
     * @param stream the stream to read
     * @return the index
     * @throws IOException if the stream cannot be read
     */
    public static CityIndex load(InputStream stream) throws IOException {
        final List<Location> cities = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, ENCODING))) {
            String line = reader.readLine();
            while (line != null) {
                if (!line.isEmpty() && !line.startsWith("#")) {
                    addRow(cities, line);
                }
                line = reader.readLine();
            }
        }
        return new CityIndex(cities);
    }

    private static void addRow(List<Location> cities, String line) {
        final String[] parts = line.split("\t");
        if (parts.length < COLUMNS) {
            return;
        }
        try {
            cities.add(new Location(
                    Long.parseLong(parts[0]),
                    parts[1],
                    parts[2],
                    parts[3],
                    Double.parseDouble(parts[4]),
                    Double.parseDouble(parts[5]),
                    Long.parseLong(parts[6])));
        }
        catch (IllegalArgumentException brokenRow) {
            // Skip a row we cannot read. One bad line must not empty the list.
        }
    }
}
