package use_case.current_weather;

import entity.Location;

/**
 * The city the user picked.
 */
public class CurrentWeatherInputData {

    private final Location location;

    /**
     * Creates the input data.
     * @param location the city the user picked
     */
    public CurrentWeatherInputData(Location location) {
        this.location = location;
    }

    public Location getLocation() {
        return this.location;
    }
}
