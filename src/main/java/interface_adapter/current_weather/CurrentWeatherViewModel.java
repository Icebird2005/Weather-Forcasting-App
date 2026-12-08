package interface_adapter.current_weather;

import interface_adapter.ViewModel;

/**
 * The View Model for the Current Weather View.
 */
public class CurrentWeatherViewModel extends ViewModel<CurrentWeatherState> {

    /**
     * Creates the view model.
     */
    public CurrentWeatherViewModel() {
        super("current weather");
        setState(new CurrentWeatherState());
    }
}
