package use_case.search_city;

/**
 * Starts the search for a city.
 */
public interface SearchCityInputBoundary {

    /**
     * Looks for cities that match the text the user typed.
     * @param inputData the text the user typed
     */
    void execute(SearchCityInputData inputData);
}
