package data_access;

import java.util.Collections;
import java.util.List;

import entity.Location;
import use_case.RemoteServiceException;
import use_case.search_city.SearchCityDataAccessInterface;

/**
 * The start of the city search chain. It is what the use case talks to; the
 * steps behind it are a detail of this layer.
 */
public class ChainedCitySuggestionDataAccessObject implements SearchCityDataAccessInterface {

    private final SuggestionHandler first;

    /**
     * Creates the data access object.
     * @param first the first step to try
     */
    public ChainedCitySuggestionDataAccessObject(SuggestionHandler first) {
        this.first = first;
    }

    @Override
    public List<Location> suggest(String query, int limit) throws RemoteServiceException {
        return this.first.handle(query, limit).orElse(Collections.emptyList());
    }
}
