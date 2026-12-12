package interface_adapter.tomorrow_forecast;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

import interface_adapter.UnitSettings;
import interface_adapter.UnitViewModel;
import use_case.tomorrow_forecast.TomorrowForecastOutputBoundary;
import use_case.tomorrow_forecast.TomorrowForecastOutputData;

/**
 * The Presenter for the Tomorrow Use Case.
 * It turns the numbers into the words the card shows, in the units the user
 * picked. When the units change it words the same forecast again.
 */
public class TomorrowForecastPresenter implements TomorrowForecastOutputBoundary {

    private static final String DEGREES = "\u00B0";
    private static final DateTimeFormatter DAY_FORMAT =
            DateTimeFormatter.ofPattern("EEE, MMM d", Locale.ENGLISH);

    private final TomorrowForecastViewModel viewModel;
    private final UnitViewModel unitViewModel;
    private TomorrowForecastOutputData lastForecast;

    /**
     * Creates the presenter, showing metric units.
     * @param viewModel the view model to update
     */
    public TomorrowForecastPresenter(TomorrowForecastViewModel viewModel) {
        this(viewModel, new UnitViewModel());
    }

    /**
     * Creates the presenter.
     * @param viewModel the view model to update
     * @param unitViewModel the units to show the numbers in
     */
    public TomorrowForecastPresenter(TomorrowForecastViewModel viewModel, UnitViewModel unitViewModel) {
        this.viewModel = viewModel;
        this.unitViewModel = unitViewModel;
        unitViewModel.addPropertyChangeListener(event -> showAgain());
    }

    @Override
    public synchronized void prepareSuccessView(TomorrowForecastOutputData outputData) {
        this.lastForecast = outputData;
        show(outputData);
    }

    @Override
    public synchronized void prepareFailView(String error) {
        this.lastForecast = null;
        final TomorrowForecastState state = new TomorrowForecastState();
        state.setErrorMessage(error);
        this.viewModel.setState(state);
        this.viewModel.firePropertyChanged();
    }

    private synchronized void showAgain() {
        if (this.lastForecast != null) {
            show(this.lastForecast);
        }
    }

    private void show(TomorrowForecastOutputData outputData) {
        final UnitSettings units = this.unitViewModel.getState();

        final TomorrowForecastState state = new TomorrowForecastState();
        state.setDayText("Tomorrow - " + DAY_FORMAT.format(outputData.getDay()));
        state.setTemperatureText(Math.round(units.getTemperature().convert(outputData.getMaxTemperature())) + DEGREES
                + " / " + Math.round(units.getTemperature().convert(outputData.getMinTemperature())) + DEGREES);
        state.setConditionText(outputData.getCondition());
        state.setPrecipitationText("Rain or snow "
                + outputData.getPrecipitationProbability() + "%");
        state.setWindText("Wind up to " + Math.round(units.getSpeed().convert(outputData.getWindSpeed()))
                + " " + units.getSpeed().getSymbol());
        state.setAdviceText(outputData.getAdvice());

        this.viewModel.setState(state);
        this.viewModel.firePropertyChanged();
    }
}
