package data_access;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import entity.Location;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileDefaultCityDataAccessObjectTest {

    private static final Location TORONTO =
            new Location(0L, "Toronto", "Ontario", "Canada", 43.70011, -79.4163);

    @TempDir
    Path folder;

    @Test
    void testTheCityIsStillThereInANewInstance() throws IOException {
        final String path = this.folder.resolve("data/default-city.json").toString();

        new FileDefaultCityDataAccessObject(path).saveDefaultCity(TORONTO);
        final Optional<Location> remembered =
                new FileDefaultCityDataAccessObject(path).getDefaultCity();

        assertTrue(remembered.isPresent());
        assertEquals("Toronto - Ontario, Canada", remembered.get().displayName());
        assertEquals(43.70011, remembered.get().getLatitude(), 0.00001);
        assertEquals(-79.4163, remembered.get().getLongitude(), 0.00001);
    }

    @Test
    void testNothingSavedMeansNoCity() throws IOException {
        final FileDefaultCityDataAccessObject dataAccess =
                new FileDefaultCityDataAccessObject(this.folder.resolve("missing.json").toString());

        assertFalse(dataAccess.getDefaultCity().isPresent());
    }

    @Test
    void testABrokenFileMeansNoCity() throws IOException {
        final Path file = this.folder.resolve("broken.json");
        Files.write(file, "not json".getBytes(StandardCharsets.UTF_8));

        assertFalse(new FileDefaultCityDataAccessObject(file.toString())
                .getDefaultCity().isPresent());
    }

    @Test
    void testClearingForgetsTheCity() throws IOException {
        final String path = this.folder.resolve("data/default-city.json").toString();
        final FileDefaultCityDataAccessObject dataAccess = new FileDefaultCityDataAccessObject(path);

        dataAccess.saveDefaultCity(TORONTO);
        dataAccess.clearDefaultCity();

        assertFalse(dataAccess.getDefaultCity().isPresent());
    }

    @Test
    void testClearingWhenNothingWasSavedIsFine() throws IOException {
        final FileDefaultCityDataAccessObject dataAccess =
                new FileDefaultCityDataAccessObject(this.folder.resolve("missing.json").toString());

        dataAccess.clearDefaultCity();

        assertFalse(dataAccess.getDefaultCity().isPresent());
    }
}
