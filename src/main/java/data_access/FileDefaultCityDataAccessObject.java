package data_access;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

import org.json.JSONException;
import org.json.JSONObject;

import entity.Location;
import use_case.save_default_city.SaveDefaultCityDataAccessInterface;

/**
 * Remembers one city in a small JSON file.
 * <p>
 * A missing or broken file means the same as no remembered city, so a damaged
 * file never stops the app from starting.
 */
public class FileDefaultCityDataAccessObject implements SaveDefaultCityDataAccessInterface {

    private static final String ENCODING = "UTF-8";

    private final Path file;

    /**
     * Creates the data access object.
     * @param path the file to read and write
     */
    public FileDefaultCityDataAccessObject(String path) {
        this.file = Paths.get(path);
    }

    @Override
    public Optional<Location> getDefaultCity() throws IOException {
        if (!Files.exists(this.file)) {
            return Optional.empty();
        }

        final String json = new String(Files.readAllBytes(this.file), ENCODING);
        try {
            final JSONObject city = new JSONObject(json);
            return Optional.of(new Location(
                    0L,
                    city.getString("name"),
                    city.optString("region", ""),
                    city.optString("country", ""),
                    city.getDouble("latitude"),
                    city.getDouble("longitude")));
        }
        catch (JSONException problem) {
            return Optional.empty();
        }
    }

    @Override
    public void saveDefaultCity(Location location) throws IOException {
        final JSONObject city = new JSONObject();
        city.put("name", location.getName());
        city.put("region", location.getRegion());
        city.put("country", location.getCountry());
        city.put("latitude", location.getLatitude());
        city.put("longitude", location.getLongitude());

        final Path folder = this.file.getParent();
        if (folder != null) {
            Files.createDirectories(folder);
        }
        Files.write(this.file, city.toString(2).getBytes(ENCODING));
    }

    @Override
    public void clearDefaultCity() throws IOException {
        Files.deleteIfExists(this.file);
    }
}
