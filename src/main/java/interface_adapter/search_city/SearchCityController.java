package interface_adapter.search_city;

import use_case.search_city.SearchCityInputBoundary;
import use_case.search_city.SearchCityInputData;

/**
 * Turns the text the user typed into a call to the use case.
 */
public class SearchCityController {

    private final SearchCityInputBoundary interactor;

    /**
     * Creates the controller.
     * @param interactor the use case to start
     */
    public SearchCityController(SearchCityInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Looks for cities that match the text.
     * @param query the text the user typed
     */
    public void execute(String query) {
        this.interactor.execute(new SearchCityInputData(query));
    }
}
