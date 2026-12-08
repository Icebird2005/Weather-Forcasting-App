package use_case.current_weather;

/**
 * Starts the current weather use case.
 */
public interface CurrentWeatherInputBoundary {

    /**
     * Gets the weather right now for the chosen city.
     * @param inputData the city the user picked
     */
    void execute(CurrentWeatherInputData inputData);
}
