package interface_adapter.save_default_city;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import entity.Location;
import org.junit.jupiter.api.Test;

import use_case.CityData;
import use_case.save_default_city.SaveDefaultCityOutputData;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SaveDefaultCityPresenterTest {

    private static final CityData TORONTO = CityData.of(
            new Location(0L, "Toronto", "Ontario", "Canada", 43.70011, -79.4163));

    @Test
    void testALoadedCityIsPassedOn() {
        final List<CityData> chosen = new ArrayList<>();

        new SaveDefaultCityPresenter(chosen::add)
                .prepareLoadedView(new SaveDefaultCityOutputData(Optional.of(TORONTO)));

        assertEquals(1, chosen.size());
        assertEquals("Toronto - Ontario, Canada", chosen.get(0).displayName());
    }

    @Test
    void testNothingLoadedPassesNothingOn() {
        final List<CityData> chosen = new ArrayList<>();

        new SaveDefaultCityPresenter(chosen::add)
                .prepareLoadedView(new SaveDefaultCityOutputData(Optional.empty()));

        assertTrue(chosen.isEmpty());
    }

    @Test
    void testAFailedSaveIsQuiet() {
        final List<CityData> chosen = new ArrayList<>();

        new SaveDefaultCityPresenter(chosen::add).prepareFailView("Could not save");

        assertTrue(chosen.isEmpty());
    }
}
