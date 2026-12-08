package interface_adapter.tomorrow_forecast;

import org.junit.jupiter.api.Test;

import use_case.CityData;
import use_case.tomorrow_forecast.TomorrowForecastInputBoundary;
import use_case.tomorrow_forecast.TomorrowForecastInputData;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TomorrowForecastControllerTest {

    private static final CityData TORONTO =
            new CityData("Toronto", "Ontario", "Canada", 43.70011, -79.4163);

    @Test
    void testTheCityIsPassedToTheUseCase() {
        final RecordingInteractor interactor = new RecordingInteractor();

        new TomorrowForecastController(interactor).execute(TORONTO);

        assertEquals("Toronto - Ontario, Canada", interactor.getAskedCity().displayName());
        assertEquals(-79.4163, interactor.getAskedCity().getLongitude(), 0.00001);
    }

    /**
     * A use case that remembers what it was asked.
     */
    private static final class RecordingInteractor implements TomorrowForecastInputBoundary {

        private CityData askedCity;

        @Override
        public void execute(TomorrowForecastInputData inputData) {
            this.askedCity = inputData.getCity();
        }

        private CityData getAskedCity() {
            return this.askedCity;
        }
    }
}
