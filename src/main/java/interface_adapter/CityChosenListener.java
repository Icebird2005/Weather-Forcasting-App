package interface_adapter;

import entity.Location;

/**
 * Something in the window that wants to know when a city is chosen.
 * <p>
 * The search box produces this event, and the current weather and tomorrow use
 * cases react to it. It lives in this layer so a presenter can use it too.
 */
public interface CityChosenListener {

    /**
     * A city was chosen.
     * @param location the city
     */
    void cityChosen(Location location);
}
