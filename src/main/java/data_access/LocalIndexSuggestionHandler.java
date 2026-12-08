package data_access;

import java.util.List;
import java.util.Optional;

import entity.Location;
import use_case.RemoteServiceException;

/**
 * The first step of the city search: the list that comes with the app.
 * It answers in no time and without the network.
 */
public class LocalIndexSuggestionHandler extends SuggestionHandler {

    private static final int MIN_LENGTH = 2;

    private final CityIndex index;

    /**
     * Creates the step.
     * @param index the city list that comes with the app
     */
    public LocalIndexSuggestionHandler(CityIndex index) {
        this.index = index;
    }

    @Override
    public Optional<List<Location>> handle(String query, int limit) throws RemoteServiceException {
        final Optional<List<Location>> answer;
        if (query.trim().length() < MIN_LENGTH) {
            answer = askNext(query, limit);
        }
        else {
            final List<Location> found = this.index.startingWith(query, limit);
            if (found.isEmpty()) {
                answer = askNext(query, limit);
            }
            else {
                answer = Optional.of(found);
            }
        }
        return answer;
    }
}
