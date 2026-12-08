package interface_adapter.current_weather;

import entity.Location;
import org.junit.jupiter.api.Test;

import use_case.CityData;
import use_case.current_weather.CurrentWeatherOutputData;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CurrentWeatherPresenterTest {

    private static final Location TORONTO =
            new Location(0L, "Toronto", "Ontario", "Canada", 43.70011, -79.4163);
    private static final CityData TORONTO_DATA = CityData.of(TORONTO);

    private static final CurrentWeatherOutputData READING = new CurrentWeatherOutputData(
            TORONTO_DATA, -1.4, -5.0, 78, 14.4, "Snow");

    @Test
    void testTheCardTextIsFilledIn() {
        final CurrentWeatherViewModel viewModel = new CurrentWeatherViewModel();

        new CurrentWeatherPresenter(viewModel).prepareSuccessView(READING);

        final CurrentWeatherState state = viewModel.getState();
        assertEquals("Toronto - Ontario, Canada", state.getCityText());
        assertEquals("-1 \u00B0C", state.getTemperatureText());
        assertEquals("Feels like -5 \u00B0C", state.getFeelsLikeText());
        assertEquals("Snow", state.getConditionText());
        assertEquals("Humidity 78%", state.getHumidityText());
        assertEquals("Wind 14 km/h", state.getWindText());
        assertEquals("", state.getErrorMessage());
    }

    @Test
    void testTheCityIsKeptSoTheDefaultButtonCanSaveIt() {
        final CurrentWeatherViewModel viewModel = new CurrentWeatherViewModel();

        new CurrentWeatherPresenter(viewModel).prepareSuccessView(READING);

        assertEquals("Toronto - Ontario, Canada", viewModel.getState().getCity().displayName());
        assertEquals(43.70011, viewModel.getState().getCity().getLatitude(), 0.00001);
    }

    @Test
    void testTheErrorIsShown() {
        final CurrentWeatherViewModel viewModel = new CurrentWeatherViewModel();

        new CurrentWeatherPresenter(viewModel).prepareFailView("Can't reach the weather service.");

        assertEquals("Can't reach the weather service.", viewModel.getState().getErrorMessage());
    }

    @Test
    void testTheViewIsToldWhenTheStateChanges() {
        final CurrentWeatherViewModel viewModel = new CurrentWeatherViewModel();
        final int[] told = {0};
        viewModel.addPropertyChangeListener(event -> told[0] = told[0] + 1);

        new CurrentWeatherPresenter(viewModel).prepareSuccessView(READING);

        assertEquals(1, told[0]);
    }
}
