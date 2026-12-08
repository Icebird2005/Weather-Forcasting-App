package use_case.save_default_city;

import use_case.CityData;

/**
 * The city to remember.
 */
public class SaveDefaultCityInputData {

    private final CityData city;

    /**
     * Creates the input data.
     * @param city the city the user picked
     */
    public SaveDefaultCityInputData(CityData city) {
        this.city = city;
    }

    public CityData getCity() {
        return this.city;
    }
}
