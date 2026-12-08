package interface_adapter.tomorrow_forecast;

import interface_adapter.ViewModel;

/**
 * The View Model for the Tomorrow View.
 */
public class TomorrowForecastViewModel extends ViewModel<TomorrowForecastState> {

    public TomorrowForecastViewModel() {
        super("tomorrow");
        setState(new TomorrowForecastState());
    }
}
