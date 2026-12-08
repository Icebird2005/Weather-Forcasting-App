package view;

import entity.Location;

/**
 * Something in the window that wants to know when the user picks a city.
 */
public interface CityChosenListener {

    /**
     * The user picked a city.
     * @param location the city the user picked
     */
    void cityChosen(Location location);
}
