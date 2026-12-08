package use_case.save_default_city;

import java.util.Optional;

import use_case.CityData;

/**
 * The city that was remembered, as plain data.
 */
public class SaveDefaultCityOutputData {

    private final Optional<CityData> city;

    /**
     * Creates the output data.
     * @param city the remembered city, or empty
     */
    public SaveDefaultCityOutputData(Optional<CityData> city) {
        this.city = city;
    }

    public Optional<CityData> getCity() {
        return this.city;
    }
}
