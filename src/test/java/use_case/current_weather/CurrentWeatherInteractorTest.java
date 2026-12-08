package use_case.current_weather;

import entity.Location;
import entity.WeatherCondition;
import entity.WeatherSnapshot;
import org.junit.jupiter.api.Test;

import use_case.CityData;
import use_case.RemoteServiceException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

class CurrentWeatherInteractorTest {

    private static final Location TORONTO =
            new Location(0L, "Toronto", "Ontario", "Canada", 43.70011, -79.4163);
    private static final CityData TORONTO_DATA = CityData.of(TORONTO);

    private static final WeatherSnapshot SNAPSHOT = new WeatherSnapshot(
            TORONTO, -1.4, -5.0, 78, 14.4, WeatherCondition.SNOW, false);

    @Test
    void testTheWeatherIsGivenToThePresenterAsPlainData() {
        final CurrentWeatherOutputBoundary presenter = new CurrentWeatherOutputBoundary() {
            @Override
            public void prepareSuccessView(CurrentWeatherOutputData outputData) {
                assertEquals("Toronto - Ontario, Canada", outputData.getCity().displayName());
                assertEquals(-1.4, outputData.getTemperature(), 0.001);
                assertEquals(-5.0, outputData.getFeelsLike(), 0.001);
                assertEquals(78, outputData.getHumidity());
                assertEquals(14.4, outputData.getWindSpeed(), 0.001);
                assertEquals("Snow", outputData.getCondition());
            }

            @Override
            public void prepareFailView(String error) {
                fail("Failure is not expected.");
            }
        };

        new CurrentWeatherInteractor(new FakeDataAccess(SNAPSHOT), presenter)
                .execute(new CurrentWeatherInputData(TORONTO_DATA));
    }

    @Test
    void testTheCityIsTurnedIntoAnEntityForTheDataAccess() {
        final FakeDataAccess dataAccess = new FakeDataAccess(SNAPSHOT);

        new CurrentWeatherInteractor(dataAccess, new SilentPresenter())
                .execute(new CurrentWeatherInputData(TORONTO_DATA));

        assertEquals(TORONTO, dataAccess.getAskedLocation());
    }

    @Test
    void testFailureIsReported() {
        final CurrentWeatherOutputBoundary presenter = new CurrentWeatherOutputBoundary() {
            @Override
            public void prepareSuccessView(CurrentWeatherOutputData outputData) {
                fail("Success is not expected.");
            }

            @Override
            public void prepareFailView(String error) {
                assertEquals("Can't reach the weather service. Try again.", error);
            }
        };

        final FakeDataAccess dataAccess = new FakeDataAccess(SNAPSHOT);
        dataAccess.setFailing(true);

        new CurrentWeatherInteractor(dataAccess, presenter)
                .execute(new CurrentWeatherInputData(TORONTO_DATA));
    }

    /**
     * A data access that answers with a fixed snapshot, or fails when asked to.
     */
    private static final class FakeDataAccess implements CurrentWeatherDataAccessInterface {

        private final WeatherSnapshot snapshot;
        private boolean failing;
        private Location askedLocation;

        private FakeDataAccess(WeatherSnapshot snapshot) {
            this.snapshot = snapshot;
        }

        @Override
        public WeatherSnapshot getCurrentWeather(Location location) throws RemoteServiceException {
            this.askedLocation = location;
            if (this.failing) {
                throw new RemoteServiceException("The service is down");
            }
            return this.snapshot;
        }

        private void setFailing(boolean failing) {
            this.failing = failing;
        }

        private Location getAskedLocation() {
            return this.askedLocation;
        }
    }

    /**
     * A presenter that ignores everything.
     */
    private static final class SilentPresenter implements CurrentWeatherOutputBoundary {

        @Override
        public void prepareSuccessView(CurrentWeatherOutputData outputData) {
        }

        @Override
        public void prepareFailView(String error) {
        }
    }
}
