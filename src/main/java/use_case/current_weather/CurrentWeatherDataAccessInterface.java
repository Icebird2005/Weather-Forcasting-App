package use_case.current_weather;

import entity.Location;
import entity.WeatherSnapshot;
import use_case.RemoteServiceException;

/**
 * Gets the weather right now for a place.
 */
public interface CurrentWeatherDataAccessInterface {

    /**
     * Asks for the current weather.
     * @param location the city to ask about
     * @return the weather right now
     * @throws RemoteServiceException if the weather service fails
     */
    WeatherSnapshot getCurrentWeather(Location location) throws RemoteServiceException;
}
