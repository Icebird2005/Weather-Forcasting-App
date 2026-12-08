package interface_adapter;

import use_case.CityData;

/**
 * Something in the window that wants to know when a city is chosen.
 * <p>
 * The search box produces this event, and the weather use cases react to it.
 * A city crosses here as {@link CityData}, because entities never reach this layer.
 */
public interface CityChosenListener {

    /**
     * A city was chosen.
     * @param city the city
     */
    void cityChosen(CityData city);
}
