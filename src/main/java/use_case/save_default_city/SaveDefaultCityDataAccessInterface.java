package use_case.save_default_city;

import java.io.IOException;
import java.util.Optional;

import entity.Location;

/**
 * Remembers one city, so the app can open on it next time.
 */
public interface SaveDefaultCityDataAccessInterface {

    /**
     * Reads the remembered city.
     * @return the city, or empty when nothing was saved
     * @throws IOException if the file cannot be read
     */
    Optional<Location> getDefaultCity() throws IOException;

    /**
     * Remembers a city.
     * @param location the city to remember
     * @throws IOException if the file cannot be written
     */
    void saveDefaultCity(Location location) throws IOException;

    /**
     * Forgets the remembered city, if there is one.
     * @throws IOException if the file cannot be removed
     */
    void clearDefaultCity() throws IOException;
}
