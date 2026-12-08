package use_case.save_default_city;

import entity.Location;

/**
 * The city to remember.
 */
public class SaveDefaultCityInputData {

    private final Location location;

    /**
     * Creates the input data.
     * @param location the city the user picked
     */
    public SaveDefaultCityInputData(Location location) {
        this.location = location;
    }

    public Location getLocation() {
        return this.location;
    }
}
