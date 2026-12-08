package use_case.current_weather;

import entity.Location;
import entity.WeatherCondition;
import entity.WeatherSnapshot;
import org.junit.jupiter.api.Test;

import use_case.RemoteServiceException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

class CurrentWeatherInteractorTest {

    private static final Location TORONTO =
            new Location(6167865L, "Toronto", "Ontario", "Canada", 43.70011, -79.4163);

    private static final WeatherSnapshot SNAPSHOT = new WeatherSnapshot(
            TORONTO, -1.4, -5.0, 78, 14.4, WeatherCondition.SNOW, false);

    @Test
    void testTheWeatherIsGivenToThePresenter() {
        final CurrentWeatherOutputBoundary presenter = new CurrentWeatherOutputBoundary() {
            @Override
            public void prepareSuccessView(CurrentWeatherOutputData outputData) {
                assertEquals(SNAPSHOT, outputData.getSnapshot());
            }

            @Override
            public void prepareFailView(String error) {
                fail("Failure is not expected.");
            }
        };

        new CurrentWeatherInteractor(answeringWith(SNAPSHOT), presenter)
                .execute(new CurrentWeatherInputData(TORONTO));
    }

    @Test
    void testTheCityIsPassedToTheDataAccess() {
        final FakeDataAccess dataAccess = new FakeDataAccess(SNAPSHOT);

        new CurrentWeatherInteractor(dataAccess, new SilentPresenter())
                .execute(new CurrentWeatherInputData(TORONTO));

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
                .execute(new CurrentWeatherInputData(TORONTO));
    }

    private static CurrentWeatherDataAccessInterface answeringWith(WeatherSnapshot snapshot) {
        return new FakeDataAccess(snapshot);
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
