package interface_adapter.save_default_city;

import use_case.CityData;
import use_case.save_default_city.SaveDefaultCityInputBoundary;
import use_case.save_default_city.SaveDefaultCityInputData;

/**
 * Turns "remember this city" into a call to the use case.
 */
public class SaveDefaultCityController {

    private final SaveDefaultCityInputBoundary interactor;

    /**
     * Creates the controller.
     * @param interactor the use case to start
     */
    public SaveDefaultCityController(SaveDefaultCityInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Remembers the given city.
     * @param city the city to remember
     */
    public void save(CityData city) {
        this.interactor.save(new SaveDefaultCityInputData(city));
    }

    /**
     * Reads the remembered city.
     */
    public void load() {
        this.interactor.load();
    }

    /**
     * Forgets the remembered city.
     */
    public void clear() {
        this.interactor.clear();
    }
}
