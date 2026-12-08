package use_case.current_weather;

import use_case.CityData;

/**
 * The city the user picked.
 */
public class CurrentWeatherInputData {

    private final CityData city;

    /**
     * Creates the input data.
     * @param city the city the user picked
     */
    public CurrentWeatherInputData(CityData city) {
        this.city = city;
    }

    public CityData getCity() {
        return this.city;
    }
}
