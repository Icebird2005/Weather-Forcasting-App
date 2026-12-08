package interface_adapter.save_default_city;

import entity.Location;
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
     * @param location the city to remember
     */
    public void save(Location location) {
        this.interactor.save(new SaveDefaultCityInputData(location));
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
