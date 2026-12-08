package interface_adapter.current_weather;

import org.junit.jupiter.api.Test;

import use_case.CityData;
import use_case.current_weather.CurrentWeatherInputBoundary;
import use_case.current_weather.CurrentWeatherInputData;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CurrentWeatherControllerTest {

    private static final CityData TORONTO =
            new CityData("Toronto", "Ontario", "Canada", 43.70011, -79.4163);

    @Test
    void testTheCityIsPassedToTheUseCase() {
        final RecordingInteractor interactor = new RecordingInteractor();

        new CurrentWeatherController(interactor).execute(TORONTO);

        assertEquals("Toronto - Ontario, Canada", interactor.getAskedCity().displayName());
        assertEquals(43.70011, interactor.getAskedCity().getLatitude(), 0.00001);
    }

    /**
     * A use case that remembers what it was asked.
     */
    private static final class RecordingInteractor implements CurrentWeatherInputBoundary {

        private CityData askedCity;

        @Override
        public void execute(CurrentWeatherInputData inputData) {
            this.askedCity = inputData.getCity();
        }

        private CityData getAskedCity() {
            return this.askedCity;
        }
    }
}
