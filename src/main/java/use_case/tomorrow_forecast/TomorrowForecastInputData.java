package use_case.tomorrow_forecast;

import use_case.CityData;

/**
 * The city the user picked.
 */
public class TomorrowForecastInputData {

    private final CityData city;

    /**
     * Creates the input data.
     * @param city the city the user picked
     */
    public TomorrowForecastInputData(CityData city) {
        this.city = city;
    }

    public CityData getCity() {
        return this.city;
    }
}
