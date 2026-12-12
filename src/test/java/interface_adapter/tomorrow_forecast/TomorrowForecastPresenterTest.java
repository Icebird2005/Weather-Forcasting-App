package interface_adapter.tomorrow_forecast;

import java.time.LocalDate;

import interface_adapter.SpeedUnit;
import interface_adapter.TemperatureUnit;
import interface_adapter.UnitViewModel;
import org.junit.jupiter.api.Test;

import use_case.tomorrow_forecast.TomorrowForecastOutputData;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TomorrowForecastPresenterTest {

    private static final TomorrowForecastOutputData FORECAST = new TomorrowForecastOutputData(
            LocalDate.of(2026, 12, 9), -9.5, -3.0, 80, 25.0, "Snow", "Take an umbrella.");

    @Test
    void testTheCardTextIsFilledIn() {
        final TomorrowForecastViewModel viewModel = new TomorrowForecastViewModel();

        new TomorrowForecastPresenter(viewModel).prepareSuccessView(FORECAST);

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
    void testSwitchingUnitsWordsTheSameForecastAgain() {
        final TomorrowForecastViewModel viewModel = new TomorrowForecastViewModel();
        final UnitViewModel units = new UnitViewModel();
        new TomorrowForecastPresenter(viewModel, units).prepareSuccessView(FORECAST);

        units.selectTemperature(TemperatureUnit.FAHRENHEIT);

        final TomorrowForecastState state = viewModel.getState();
        assertEquals("27\u00B0 / 15\u00B0", state.getTemperatureText());
        assertEquals("Wind up to 25 km/h", state.getWindText());

        units.selectSpeed(SpeedUnit.MILES_PER_HOUR);

        assertEquals("27\u00B0 / 15\u00B0", viewModel.getState().getTemperatureText());
        assertEquals("Wind up to 16 mph", viewModel.getState().getWindText());
        assertEquals("Rain or snow 80%", viewModel.getState().getPrecipitationText());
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

        new TomorrowForecastPresenter(viewModel).prepareSuccessView(FORECAST);

        assertEquals(1, told[0]);
    }
}
