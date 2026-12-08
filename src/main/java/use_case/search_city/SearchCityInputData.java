package use_case.search_city;

/**
 * The text the user typed.
 */
public class SearchCityInputData {

    private final String query;

    /**
     * Creates the input data.
     * @param query the text the user typed
     */
    public SearchCityInputData(String query) {
        this.query = query;
    }

    public String getQuery() {
        return this.query;
    }
}
