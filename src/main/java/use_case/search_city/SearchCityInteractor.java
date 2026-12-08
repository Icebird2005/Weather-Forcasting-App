package use_case.search_city;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;

import entity.Location;
import use_case.CityData;
import use_case.RemoteServiceException;

/**
 * The Search City Interactor.
 */
public class SearchCityInteractor implements SearchCityInputBoundary {

    private static final int MIN_LENGTH = 2;
    private static final int MAX_SUGGESTIONS = 8;
    private static final String FAILURE_MESSAGE =
            "Can't reach the city lookup. Check your connection.";

    private final SearchCityDataAccessInterface dataAccess;
    private final SearchCityOutputBoundary presenter;

    /**
     * Creates the interactor.
     * @param dataAccess the place the cities come from
     * @param presenter the presenter to tell
     */
    public SearchCityInteractor(SearchCityDataAccessInterface dataAccess,
                                SearchCityOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(SearchCityInputData inputData) {
        final String query = inputData.getQuery() == null ? "" : inputData.getQuery().trim();

        if (query.length() < MIN_LENGTH) {
            this.presenter.prepareSuccessView(
                    new CitySuggestionsOutputData(query, Collections.emptyList()));
        }
        else {
            search(query);
        }
    }

    private void search(String query) {
        try {
            final List<Location> found = this.dataAccess.suggest(query, MAX_SUGGESTIONS);
            this.presenter.prepareSuccessView(
                    new CitySuggestionsOutputData(query, asPlainData(found)));
        }
        catch (RemoteServiceException problem) {
            this.presenter.prepareFailView(FAILURE_MESSAGE);
        }
    }

    private static List<CityData> asPlainData(List<Location> found) {
        final List<CityData> suggestions = new ArrayList<>();
        for (Location city : new LinkedHashSet<>(found)) {
            suggestions.add(CityData.of(city));
        }
        return suggestions;
    }
}
