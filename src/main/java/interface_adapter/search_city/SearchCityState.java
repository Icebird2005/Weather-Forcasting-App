package interface_adapter.search_city;

import java.util.ArrayList;
import java.util.List;

import entity.Location;

/**
 * What the search panel shows.
 */
public class SearchCityState {

    private String query = "";
    private List<Location> suggestions = new ArrayList<>();
    private String errorMessage = "";

    public String getQuery() {
        return this.query;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public List<Location> getSuggestions() {
        return this.suggestions;
    }

    public void setSuggestions(List<Location> suggestions) {
        this.suggestions = suggestions;
    }

    public String getErrorMessage() {
        return this.errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
