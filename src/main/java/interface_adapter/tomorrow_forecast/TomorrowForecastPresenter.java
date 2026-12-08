package interface_adapter.tomorrow_forecast;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

import use_case.tomorrow_forecast.TomorrowForecastOutputBoundary;
import use_case.tomorrow_forecast.TomorrowForecastOutputData;

/**
 * The Presenter for the Tomorrow Use Case.
 * It turns the numbers into the words the card shows.
 */
public class TomorrowForecastPresenter implements TomorrowForecastOutputBoundary {

    private static final String DEGREES = "\u00B0";
    private static final DateTimeFormatter DAY_FORMAT =
            DateTimeFormatter.ofPattern("EEE, MMM d", Locale.ENGLISH);

    private final TomorrowForecastViewModel viewModel;

    /**
     * Creates the presenter.
     * @param viewModel the view model to update
     */
    public TomorrowForecastPresenter(TomorrowForecastViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(TomorrowForecastOutputData outputData) {
        final TomorrowForecastState state = new TomorrowForecastState();
        state.setDayText("Tomorrow - " + DAY_FORMAT.format(outputData.getDay()));
        state.setTemperatureText(Math.round(outputData.getMaxTemperature()) + DEGREES
                + " / " + Math.round(outputData.getMinTemperature()) + DEGREES);
        state.setConditionText(outputData.getCondition());
        state.setPrecipitationText("Rain or snow "
                + outputData.getPrecipitationProbability() + "%");
        state.setWindText("Wind up to " + Math.round(outputData.getWindSpeed()) + " km/h");
        state.setAdviceText(outputData.getAdvice());

        this.viewModel.setState(state);
        this.viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String error) {
        final TomorrowForecastState state = new TomorrowForecastState();
        state.setErrorMessage(error);
        this.viewModel.setState(state);
        this.viewModel.firePropertyChanged();
    }
}
