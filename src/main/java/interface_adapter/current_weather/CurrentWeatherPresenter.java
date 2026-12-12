package interface_adapter.current_weather;

import interface_adapter.UnitSettings;
import interface_adapter.UnitViewModel;
import use_case.current_weather.CurrentWeatherOutputBoundary;
import use_case.current_weather.CurrentWeatherOutputData;

/**
 * The Presenter for the Current Weather Use Case.
 * It turns the numbers into the words the card shows, in the units the user
 * picked. When the units change it words the same reading again.
 */
public class CurrentWeatherPresenter implements CurrentWeatherOutputBoundary {

    private final CurrentWeatherViewModel viewModel;
    private final UnitViewModel unitViewModel;
    private CurrentWeatherOutputData lastReading;

    /**
     * Creates the presenter, showing metric units.
     * @param viewModel the view model to update
     */
    public CurrentWeatherPresenter(CurrentWeatherViewModel viewModel) {
        this(viewModel, new UnitViewModel());
    }

    /**
     * Creates the presenter.
     * @param viewModel the view model to update
     * @param unitViewModel the units to show the numbers in
     */
    public CurrentWeatherPresenter(CurrentWeatherViewModel viewModel, UnitViewModel unitViewModel) {
        this.viewModel = viewModel;
        this.unitViewModel = unitViewModel;
        unitViewModel.addPropertyChangeListener(event -> showAgain());
    }

    @Override
    public synchronized void prepareSuccessView(CurrentWeatherOutputData outputData) {
        this.lastReading = outputData;
        show(outputData);
    }

    @Override
    public synchronized void prepareFailView(String error) {
        this.lastReading = null;
        final CurrentWeatherState state = new CurrentWeatherState();
        state.setErrorMessage(error);
        this.viewModel.setState(state);
        this.viewModel.firePropertyChanged();
    }

    private synchronized void showAgain() {
        if (this.lastReading != null) {
            show(this.lastReading);
        }
    }

    private void show(CurrentWeatherOutputData outputData) {
        final UnitSettings units = this.unitViewModel.getState();
        final String degrees = " " + units.getTemperature().getSymbol();

        final CurrentWeatherState state = new CurrentWeatherState();
        state.setCity(outputData.getCity());
        state.setCityText(outputData.getCity().displayName());
        state.setTemperatureText(Math.round(units.getTemperature().convert(outputData.getTemperature())) + degrees);
        state.setFeelsLikeText("Feels like "
                + Math.round(units.getTemperature().convert(outputData.getFeelsLike())) + degrees);
        state.setConditionText(outputData.getCondition());
        state.setHumidityText("Humidity " + outputData.getHumidity() + "%");
        state.setWindText("Wind " + Math.round(units.getSpeed().convert(outputData.getWindSpeed()))
                + " " + units.getSpeed().getSymbol());

        this.viewModel.setState(state);
        this.viewModel.firePropertyChanged();
    }
}
