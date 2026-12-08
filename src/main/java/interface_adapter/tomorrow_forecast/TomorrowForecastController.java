package interface_adapter.tomorrow_forecast;

import entity.Location;
import use_case.tomorrow_forecast.TomorrowForecastInputBoundary;
import use_case.tomorrow_forecast.TomorrowForecastInputData;

/**
 * Turns "the user picked this city" into a call to the use case.
 */
public class TomorrowForecastController {

    private final TomorrowForecastInputBoundary interactor;

    /**
     * Creates the controller.
     * @param interactor the use case to start
     */
    public TomorrowForecastController(TomorrowForecastInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Asks for tomorrow at the given city.
     * @param location the city the user picked
     */
    public void execute(Location location) {
        this.interactor.execute(new TomorrowForecastInputData(location));
    }
}
