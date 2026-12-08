package use_case.save_default_city;

import java.util.Optional;

import entity.Location;

/**
 * The city that was remembered.
 */
public class SaveDefaultCityOutputData {

    private final Optional<Location> city;

    /**
     * Creates the output data.
     * @param city the remembered city, or empty
     */
    public SaveDefaultCityOutputData(Optional<Location> city) {
        this.city = city;
    }

    public Optional<Location> getCity() {
        return this.city;
    }
}
