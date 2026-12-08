package data_access;

import java.util.List;
import java.util.Optional;

import entity.Location;
import use_case.RemoteServiceException;

/**
 * The last step of the city search: ask the Open-Meteo geocoding API.
 * It costs a network round trip, so it only runs when the local steps cannot
 * answer.
 */
public class RemoteGeocodingSuggestionHandler extends SuggestionHandler {

    private final OpenMeteoGeocodingDataAccessObject geocoding;

    /**
     * Creates the step.
     * @param geocoding the object that asks the API
     */
    public RemoteGeocodingSuggestionHandler(OpenMeteoGeocodingDataAccessObject geocoding) {
        this.geocoding = geocoding;
    }

    @Override
    public Optional<List<Location>> handle(String query, int limit) throws RemoteServiceException {
        final List<Location> found = this.geocoding.search(query, limit);
        final Optional<List<Location>> answer;
        if (found.isEmpty()) {
            answer = askNext(query, limit);
        }
        else {
            answer = Optional.of(found);
        }
        return answer;
    }
}
