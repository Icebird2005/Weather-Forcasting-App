package use_case.save_default_city;

/**
 * Tells the presenter what happened.
 */
public interface SaveDefaultCityOutputBoundary {

    /**
     * The remembered city has been read. It may be empty.
     * @param outputData the city, or nothing
     */
    void prepareLoadedView(SaveDefaultCityOutputData outputData);

    /**
     * The city could not be remembered.
     * @param error the message to show the user
     */
    void prepareFailView(String error);
}
