package use_case.save_default_city;

import java.io.IOException;
import java.util.Optional;

import entity.Location;
import org.junit.jupiter.api.Test;

import use_case.CityData;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SaveDefaultCityInteractorTest {

    private static final Location TORONTO =
            new Location(0L, "Toronto", "Ontario", "Canada", 43.70011, -79.4163);
    private static final CityData TORONTO_DATA = CityData.of(TORONTO);

    @Test
    void testTheCityIsSaved() {
        final FakeDataAccess dataAccess = new FakeDataAccess();
        final CountingPresenter presenter = new CountingPresenter();

        new SaveDefaultCityInteractor(dataAccess, presenter)
                .save(new SaveDefaultCityInputData(TORONTO_DATA));

        assertEquals("Toronto", dataAccess.getSaved().getName());
        assertEquals(43.70011, dataAccess.getSaved().getLatitude(), 0.00001);
        assertEquals("", presenter.getError());
    }

    @Test
    void testASaveThatFailsIsReported() {
        final FakeDataAccess dataAccess = new FakeDataAccess();
        dataAccess.setFailing(true);
        final CountingPresenter presenter = new CountingPresenter();

        new SaveDefaultCityInteractor(dataAccess, presenter)
                .save(new SaveDefaultCityInputData(TORONTO_DATA));

        assertEquals("Your city could not be saved.", presenter.getError());
    }

    @Test
    void testTheRememberedCityComesBackAsPlainData() {
        final FakeDataAccess dataAccess = new FakeDataAccess();
        dataAccess.setRemembered(Optional.of(TORONTO));
        final CountingPresenter presenter = new CountingPresenter();

        new SaveDefaultCityInteractor(dataAccess, presenter).load();

        assertTrue(presenter.getLoaded().isPresent());
        assertEquals("Toronto - Ontario, Canada", presenter.getLoaded().get().displayName());
    }

    @Test
    void testNothingRememberedMeansNothingLoaded() {
        final CountingPresenter presenter = new CountingPresenter();

        new SaveDefaultCityInteractor(new FakeDataAccess(), presenter).load();

        assertEquals(Optional.empty(), presenter.getLoaded());
    }

    @Test
    void testALoadThatFailsGivesNothing() {
        final FakeDataAccess dataAccess = new FakeDataAccess();
        dataAccess.setFailing(true);
        final CountingPresenter presenter = new CountingPresenter();

        new SaveDefaultCityInteractor(dataAccess, presenter).load();

        assertEquals(Optional.empty(), presenter.getLoaded());
    }

    @Test
    void testTheDefaultCityIsCleared() {
        final FakeDataAccess dataAccess = new FakeDataAccess();
        final CountingPresenter presenter = new CountingPresenter();

        new SaveDefaultCityInteractor(dataAccess, presenter).clear();

        assertTrue(dataAccess.wasCleared());
        assertEquals("", presenter.getError());
    }

    @Test
    void testAClearThatFailsIsReported() {
        final FakeDataAccess dataAccess = new FakeDataAccess();
        dataAccess.setFailing(true);
        final CountingPresenter presenter = new CountingPresenter();

        new SaveDefaultCityInteractor(dataAccess, presenter).clear();

        assertEquals("Your default city could not be cleared.", presenter.getError());
    }

    /**
     * A data access that remembers nothing, or fails when asked to.
     */
    private static final class FakeDataAccess implements SaveDefaultCityDataAccessInterface {

        private Optional<Location> remembered = Optional.empty();
        private Location saved;
        private boolean cleared;
        private boolean failing;

        @Override
        public Optional<Location> getDefaultCity() throws IOException {
            if (this.failing) {
                throw new IOException("Cannot read");
            }
            return this.remembered;
        }

        @Override
        public void saveDefaultCity(Location location) throws IOException {
            if (this.failing) {
                throw new IOException("Cannot write");
            }
            this.saved = location;
        }

        @Override
        public void clearDefaultCity() throws IOException {
            if (this.failing) {
                throw new IOException("Cannot delete");
            }
            this.cleared = true;
        }

        private void setRemembered(Optional<Location> remembered) {
            this.remembered = remembered;
        }

        private Location getSaved() {
            return this.saved;
        }

        private boolean wasCleared() {
            return this.cleared;
        }

        private void setFailing(boolean failing) {
            this.failing = failing;
        }
    }

    /**
     * A presenter that keeps what it was told.
     */
    private static final class CountingPresenter implements SaveDefaultCityOutputBoundary {

        private Optional<CityData> loaded = Optional.empty();
        private String error = "";

        @Override
        public void prepareLoadedView(SaveDefaultCityOutputData outputData) {
            this.loaded = outputData.getCity();
        }

        @Override
        public void prepareFailView(String error) {
            this.error = error;
        }

        private Optional<CityData> getLoaded() {
            return this.loaded;
        }

        private String getError() {
            return this.error;
        }
    }
}
