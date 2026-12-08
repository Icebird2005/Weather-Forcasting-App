package use_case.tomorrow_forecast;

import java.time.LocalDate;

import entity.DailyForecast;
import entity.Location;
import entity.WeatherCondition;
import org.junit.jupiter.api.Test;

import use_case.RemoteServiceException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

class TomorrowForecastInteractorTest {

    private static final Location TORONTO =
            new Location(6167865L, "Toronto", "Ontario", "Canada", 43.70011, -79.4163);

    private static final DailyForecast FORECAST = new DailyForecast(
            LocalDate.of(2026, 12, 9), -9.5, -3.0, WeatherCondition.SNOW, 80, 25.0);

    @Test
    void testTomorrowIsGivenToThePresenter() {
        final TomorrowForecastOutputBoundary presenter = new TomorrowForecastOutputBoundary() {
            @Override
            public void prepareSuccessView(TomorrowForecastOutputData outputData) {
                assertEquals(FORECAST, outputData.getForecast());
            }

            @Override
            public void prepareFailView(String error) {
                fail("Failure is not expected.");
            }
        };

        new TomorrowForecastInteractor(new FakeDataAccess(FORECAST), presenter)
                .execute(new TomorrowForecastInputData(TORONTO));
    }

    @Test
    void testTheCityIsPassedToTheDataAccess() {
        final FakeDataAccess dataAccess = new FakeDataAccess(FORECAST);

        new TomorrowForecastInteractor(dataAccess, new SilentPresenter())
                .execute(new TomorrowForecastInputData(TORONTO));

        assertEquals(TORONTO, dataAccess.getAskedLocation());
    }

    @Test
    void testFailureIsReported() {
        final TomorrowForecastOutputBoundary presenter = new TomorrowForecastOutputBoundary() {
            @Override
            public void prepareSuccessView(TomorrowForecastOutputData outputData) {
                fail("Success is not expected.");
            }

            @Override
            public void prepareFailView(String error) {
                assertEquals("Can't reach the forecast. Try again.", error);
            }
        };

        final FakeDataAccess dataAccess = new FakeDataAccess(FORECAST);
        dataAccess.setFailing(true);

        new TomorrowForecastInteractor(dataAccess, presenter)
                .execute(new TomorrowForecastInputData(TORONTO));
    }

    /**
     * A data access that answers with a fixed forecast, or fails when asked to.
     */
    private static final class FakeDataAccess implements TomorrowForecastDataAccessInterface {

        private final DailyForecast forecast;
        private boolean failing;
        private Location askedLocation;

        private FakeDataAccess(DailyForecast forecast) {
            this.forecast = forecast;
        }

        @Override
        public DailyForecast getTomorrowForecast(Location location) throws RemoteServiceException {
            this.askedLocation = location;
            if (this.failing) {
                throw new RemoteServiceException("The service is down");
            }
            return this.forecast;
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
    private static final class SilentPresenter implements TomorrowForecastOutputBoundary {

        @Override
        public void prepareSuccessView(TomorrowForecastOutputData outputData) {
        }

        @Override
        public void prepareFailView(String error) {
        }
    }
}
