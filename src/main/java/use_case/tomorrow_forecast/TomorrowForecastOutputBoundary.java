package use_case.tomorrow_forecast;

/**
 * Tells the presenter what happened.
 */
public interface TomorrowForecastOutputBoundary {

    /**
     * Tomorrow is there.
     * @param outputData tomorrow at the chosen city
     */
    void prepareSuccessView(TomorrowForecastOutputData outputData);

    /**
     * Tomorrow could not be read.
     * @param error the message to show the user
     */
    void prepareFailView(String error);
}
