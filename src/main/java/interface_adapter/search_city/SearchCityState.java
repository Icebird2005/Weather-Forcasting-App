package interface_adapter.search_city;

import java.util.ArrayList;
import java.util.List;

import use_case.CityData;

/**
 * What the search panel shows.
 */
public class SearchCityState {

    private String query = "";
    private List<CityData> suggestions = new ArrayList<>();
    private String errorMessage = "";

    public String getQuery() {
        return this.query;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public List<CityData> getSuggestions() {
        return this.suggestions;
    }

    public void setSuggestions(List<CityData> suggestions) {
        this.suggestions = suggestions;
    }

    public String getErrorMessage() {
        return this.errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
