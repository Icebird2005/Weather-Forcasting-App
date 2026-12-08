package use_case.search_city;

/**
 * Tells the presenter what happened.
 */
public interface SearchCityOutputBoundary {

    /**
     * The search is done. The list may be empty, which means "no city matches".
     * @param outputData the cities that were found
     */
    void prepareSuccessView(CitySuggestionsOutputData outputData);

    /**
     * The search could not be done.
     * @param error the message to show the user
     */
    void prepareFailView(String error);
}
