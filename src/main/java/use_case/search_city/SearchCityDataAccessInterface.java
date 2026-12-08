package use_case.search_city;

import java.util.List;

import entity.Location;
import use_case.RemoteServiceException;

/**
 * Finds cities whose name starts with the given text.
 */
public interface SearchCityDataAccessInterface {

    /**
     * Looks for cities.
     * @param query the text the user typed
     * @param limit the most cities to return
     * @return the cities that were found, never null
     * @throws RemoteServiceException if the lookup cannot be done
     */
    List<Location> suggest(String query, int limit) throws RemoteServiceException;
}
