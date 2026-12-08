package interface_adapter.current_weather;

import entity.WeatherSnapshot;
import use_case.current_weather.CurrentWeatherOutputBoundary;
import use_case.current_weather.CurrentWeatherOutputData;

/**
 * The Presenter for the Current Weather Use Case.
 * It turns the numbers into the words the card shows.
 */
public class CurrentWeatherPresenter implements CurrentWeatherOutputBoundary {

    private static final String DEGREES = " \u00B0C";

    private final CurrentWeatherViewModel viewModel;

    /**
     * Creates the presenter.
     * @param viewModel the view model to update
     */
    public CurrentWeatherPresenter(CurrentWeatherViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(CurrentWeatherOutputData outputData) {
        final WeatherSnapshot snapshot = outputData.getSnapshot();

        final CurrentWeatherState state = new CurrentWeatherState();
        state.setLocation(snapshot.getLocation());
        state.setCityText(snapshot.getLocation().displayName());
        state.setTemperatureText(Math.round(snapshot.getTemperature()) + DEGREES);
        state.setFeelsLikeText("Feels like " + Math.round(snapshot.getFeelsLike()) + DEGREES);
        state.setConditionText(snapshot.getCondition().getLabel());
        state.setHumidityText("Humidity " + snapshot.getHumidity() + "%");
        state.setWindText("Wind " + Math.round(snapshot.getWindSpeed()) + " km/h");

        this.viewModel.setState(state);
        this.viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String error) {
        final CurrentWeatherState state = new CurrentWeatherState();
        state.setErrorMessage(error);
        this.viewModel.setState(state);
        this.viewModel.firePropertyChanged();
    }
}
