package use_case.current_weather;

/**
 * Tells the presenter what happened.
 */
public interface CurrentWeatherOutputBoundary {

    /**
     * The weather is there.
     * @param outputData the weather right now
     */
    void prepareSuccessView(CurrentWeatherOutputData outputData);

    /**
     * The weather could not be read.
     * @param error the message to show the user
     */
    void prepareFailView(String error);
}
