package use_case.search_city;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import entity.Location;

/**
 * The cities that match the text the user typed.
 */
public class CitySuggestionsOutputData {

    private final String query;
    private final List<Location> suggestions;

    /**
     * Creates the output data.
     * @param query the text the user typed
     * @param suggestions the cities that were found
     */
    public CitySuggestionsOutputData(String query, List<Location> suggestions) {
        this.query = query;
        this.suggestions = Collections.unmodifiableList(new ArrayList<>(suggestions));
    }

    public String getQuery() {
        return this.query;
    }

    public List<Location> getSuggestions() {
        return this.suggestions;
    }
}
