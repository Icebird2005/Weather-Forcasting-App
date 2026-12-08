package interface_adapter.current_weather;

import entity.Location;
import entity.WeatherCondition;
import entity.WeatherSnapshot;
import org.junit.jupiter.api.Test;

import use_case.current_weather.CurrentWeatherOutputData;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CurrentWeatherPresenterTest {

    private static final Location TORONTO =
            new Location(6167865L, "Toronto", "Ontario", "Canada", 43.70011, -79.4163);

    private static final WeatherSnapshot SNAPSHOT =
            new WeatherSnapshot(TORONTO, -1.4, -5.0, 78, 14.4, WeatherCondition.SNOW, false);

    @Test
    void testTheCardTextIsFilledIn() {
        final CurrentWeatherViewModel viewModel = new CurrentWeatherViewModel();

        new CurrentWeatherPresenter(viewModel)
                .prepareSuccessView(new CurrentWeatherOutputData(SNAPSHOT));

        final CurrentWeatherState state = viewModel.getState();
        assertEquals(TORONTO, state.getLocation());
        assertEquals("Toronto - Ontario, Canada", state.getCityText());
        assertEquals("-1 \u00B0C", state.getTemperatureText());
        assertEquals("Feels like -5 \u00B0C", state.getFeelsLikeText());
        assertEquals("Snow", state.getConditionText());
        assertEquals("Humidity 78%", state.getHumidityText());
        assertEquals("Wind 14 km/h", state.getWindText());
        assertEquals("", state.getErrorMessage());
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

        new CurrentWeatherPresenter(viewModel)
                .prepareSuccessView(new CurrentWeatherOutputData(SNAPSHOT));

        assertEquals(1, told[0]);
    }
}
