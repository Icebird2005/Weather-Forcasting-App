package interface_adapter.tomorrow_forecast;

import use_case.CityData;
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
     * @param city the city the user picked
     */
    public void execute(CityData city) {
        this.interactor.execute(new TomorrowForecastInputData(city));
    }
}
