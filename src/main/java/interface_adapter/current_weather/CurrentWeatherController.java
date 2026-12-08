package interface_adapter.current_weather;

import use_case.CityData;
import use_case.current_weather.CurrentWeatherInputBoundary;
import use_case.current_weather.CurrentWeatherInputData;

/**
 * Turns "the user picked this city" into a call to the use case.
 */
public class CurrentWeatherController {

    private final CurrentWeatherInputBoundary interactor;

    /**
     * Creates the controller.
     * @param interactor the use case to start
     */
    public CurrentWeatherController(CurrentWeatherInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Asks for the weather of the given city.
     * @param city the city the user picked
     */
    public void execute(CityData city) {
        this.interactor.execute(new CurrentWeatherInputData(city));
    }
}
