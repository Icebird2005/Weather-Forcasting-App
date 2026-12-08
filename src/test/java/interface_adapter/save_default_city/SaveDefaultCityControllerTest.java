package interface_adapter.save_default_city;

import org.junit.jupiter.api.Test;

import use_case.CityData;
import use_case.save_default_city.SaveDefaultCityInputBoundary;
import use_case.save_default_city.SaveDefaultCityInputData;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SaveDefaultCityControllerTest {

    private static final CityData TORONTO =
            new CityData("Toronto", "Ontario", "Canada", 43.70011, -79.4163);

    @Test
    void testSavePassesTheCityOn() {
        final RecordingInteractor interactor = new RecordingInteractor();

        new SaveDefaultCityController(interactor).save(TORONTO);

        assertEquals("Toronto - Ontario, Canada", interactor.getSavedCity().displayName());
    }

    @Test
    void testLoadIsPassedOn() {
        final RecordingInteractor interactor = new RecordingInteractor();

        new SaveDefaultCityController(interactor).load();

        assertTrue(interactor.wasLoaded());
    }

    @Test
    void testClearIsPassedOn() {
        final RecordingInteractor interactor = new RecordingInteractor();

        new SaveDefaultCityController(interactor).clear();

        assertTrue(interactor.wasCleared());
    }

    /**
     * A use case that remembers what it was asked.
     */
    private static final class RecordingInteractor implements SaveDefaultCityInputBoundary {

        private CityData savedCity;
        private boolean loaded;
        private boolean cleared;

        @Override
        public void save(SaveDefaultCityInputData inputData) {
            this.savedCity = inputData.getCity();
        }

        @Override
        public void load() {
            this.loaded = true;
        }

        @Override
        public void clear() {
            this.cleared = true;
        }

        private CityData getSavedCity() {
            return this.savedCity;
        }

        private boolean wasLoaded() {
            return this.loaded;
        }

        private boolean wasCleared() {
            return this.cleared;
        }
    }
}
