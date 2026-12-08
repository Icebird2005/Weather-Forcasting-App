package data_access;

import java.util.List;
import java.util.Optional;

import entity.Location;
import use_case.RemoteServiceException;

/**
 * One step of the city search.
 * <p>
 * A step either answers the question or passes it to the next step. Steps are
 * chained in the order we want them tried, so the cheapest one comes first.
 */
public abstract class SuggestionHandler {

    private SuggestionHandler next;

    /**
     * Puts the given handler after this one.
     * @param next the handler to ask when this one cannot answer
     */
    public void setNext(SuggestionHandler next) {
        this.next = next;
    }

    /**
     * Passes the question to the next step.
     * @param query what the user typed
     * @param limit the most cities to return
     * @return what the next step found, or empty when there is no next step
     * @throws RemoteServiceException if the next step fails
     */
    protected Optional<List<Location>> askNext(String query, int limit) throws RemoteServiceException {
        final Optional<List<Location>> answer;
        if (this.next == null) {
            answer = Optional.empty();
        }
        else {
            answer = this.next.handle(query, limit);
        }
        return answer;
    }

    /**
     * Looks for cities.
     * @param query what the user typed
     * @param limit the most cities to return
     * @return the cities, or empty when this step cannot answer
     * @throws RemoteServiceException if a remote step fails
     */
    public abstract Optional<List<Location>> handle(String query, int limit) throws RemoteServiceException;
}
