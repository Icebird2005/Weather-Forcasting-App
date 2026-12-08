package use_case.tomorrow_forecast;

import entity.DailyForecast;
import entity.Location;
import use_case.RemoteServiceException;

/**
 * Gets the weather for tomorrow at a place.
 */
public interface TomorrowForecastDataAccessInterface {

    /**
     * Asks for tomorrow.
     * @param location the city to ask about
     * @return tomorrow at that city
     * @throws RemoteServiceException if the weather service fails
     */
    DailyForecast getTomorrowForecast(Location location) throws RemoteServiceException;
}
