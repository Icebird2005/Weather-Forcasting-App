package use_case.tomorrow_forecast;

import entity.Location;

/**
 * The city the user picked.
 */
public class TomorrowForecastInputData {

    private final Location location;

    /**
     * Creates the input data.
     * @param location the city the user picked
     */
    public TomorrowForecastInputData(Location location) {
        this.location = location;
    }

    public Location getLocation() {
        return this.location;
    }
}
