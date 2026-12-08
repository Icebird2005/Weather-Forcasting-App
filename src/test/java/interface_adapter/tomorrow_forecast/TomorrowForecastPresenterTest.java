package interface_adapter.tomorrow_forecast;

import java.time.LocalDate;

import entity.DailyForecast;
import entity.WeatherCondition;
import org.junit.jupiter.api.Test;

import use_case.tomorrow_forecast.TomorrowForecastOutputData;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TomorrowForecastPresenterTest {

    private static final DailyForecast FORECAST = new DailyForecast(
            LocalDate.of(2026, 12, 9), -9.5, -3.0, WeatherCondition.SNOW, 80, 25.0);

    @Test
    void testTheCardTextIsFilledIn() {
        final TomorrowForecastViewModel viewModel = new TomorrowForecastViewModel();

        new TomorrowForecastPresenter(viewModel)
                .prepareSuccessView(new TomorrowForecastOutputData(FORECAST));

        final TomorrowForecastState state = viewModel.getState();
        assertEquals("Tomorrow - Wed, Dec 9", state.getDayText());
        assertEquals("-3\u00B0 / -9\u00B0", state.getTemperatureText());
        assertEquals("Snow", state.getConditionText());
        assertEquals("Rain or snow 80%", state.getPrecipitationText());
        assertEquals("Wind up to 25 km/h", state.getWindText());
        assertEquals("Take an umbrella.", state.getAdviceText());
        assertEquals("", state.getErrorMessage());
    }

    @Test
    void testTheErrorIsShown() {
        final TomorrowForecastViewModel viewModel = new TomorrowForecastViewModel();

        new TomorrowForecastPresenter(viewModel).prepareFailView("Can't reach the forecast.");

        assertEquals("Can't reach the forecast.", viewModel.getState().getErrorMessage());
    }

    @Test
    void testTheViewIsToldWhenTheStateChanges() {
        final TomorrowForecastViewModel viewModel = new TomorrowForecastViewModel();
        final int[] told = {0};
        viewModel.addPropertyChangeListener(event -> told[0] = told[0] + 1);

        new TomorrowForecastPresenter(viewModel)
                .prepareSuccessView(new TomorrowForecastOutputData(FORECAST));

        assertEquals(1, told[0]);
    }
}
