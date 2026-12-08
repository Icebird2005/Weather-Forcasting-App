package interface_adapter.tomorrow_forecast;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

import entity.DailyForecast;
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
        final DailyForecast forecast = outputData.getForecast();

        final TomorrowForecastState state = new TomorrowForecastState();
        state.setDayText("Tomorrow - " + DAY_FORMAT.format(forecast.getDay()));
        state.setTemperatureText(Math.round(forecast.getMaxTemperature()) + DEGREES
                + " / " + Math.round(forecast.getMinTemperature()) + DEGREES);
        state.setConditionText(forecast.getCondition().getLabel());
        state.setPrecipitationText("Rain or snow " + forecast.getPrecipitationProbability() + "%");
        state.setWindText("Wind up to " + Math.round(forecast.getWindSpeed()) + " km/h");
        state.setAdviceText(forecast.getAdvice());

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
