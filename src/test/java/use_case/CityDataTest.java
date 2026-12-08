package use_case;

import entity.Location;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CityDataTest {

    @Test
    void testTheNameShowsRegionAndCountry() {
        final CityData toronto = new CityData("Toronto", "Ontario", "Canada", 43.70011, -79.4163);

        assertEquals("Toronto - Ontario, Canada", toronto.displayName());
    }

    @Test
    void testAnEmptyRegionIsLeftOut() {
        final CityData berlin = new CityData("Berlin", "", "Germany", 52.52, 13.405);

        assertEquals("Berlin, Germany", berlin.displayName());
    }

    @Test
    void testAMissingRegionIsLeftOut() {
        final CityData berlin = new CityData("Berlin", null, "Germany", 52.52, 13.405);

        assertEquals("Berlin, Germany", berlin.displayName());
    }

    @Test
    void testACityWithNoRegionOrCountryIsJustTheName() {
        final CityData somewhere = new CityData("Somewhere", null, null, 0.0, 0.0);

        assertEquals("Somewhere", somewhere.displayName());
    }

    @Test
    void testAnEntityBecomesPlainData() {
        final Location toronto = new Location("Toronto", "Ontario", "Canada",
                43.70011, -79.4163);

        final CityData data = CityData.of(toronto);

        assertEquals("Toronto", data.getName());
        assertEquals("Ontario", data.getRegion());
        assertEquals("Canada", data.getCountry());
        assertEquals(43.70011, data.getLatitude(), 0.00001);
        assertEquals(-79.4163, data.getLongitude(), 0.00001);
    }

    @Test
    void testPlainDataBecomesAnEntityAgain() {
        final CityData data = new CityData("Toronto", "Ontario", "Canada", 43.70011, -79.4163);

        final Location location = data.toLocation();

        assertEquals("Toronto - Ontario, Canada", location.displayName());
        assertEquals(43.70011, location.getLatitude(), 0.00001);
        assertEquals(-79.4163, location.getLongitude(), 0.00001);
    }
}
