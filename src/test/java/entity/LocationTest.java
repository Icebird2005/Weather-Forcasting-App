package entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LocationTest {

    private static Location toronto() {
        return new Location("Toronto", "Ontario", "Canada", 43.70011, -79.4163);
    }

    @Test
    void testDisplayNameShowsRegionAndCountry() {
        assertEquals("Toronto - Ontario, Canada", toronto().displayName());
    }

    @Test
    void testDisplayNameLeavesOutAnEmptyRegion() {
        final Location berlin = new Location("Berlin", "", "Germany", 52.52, 13.405);
        assertEquals("Berlin, Germany", berlin.displayName());
    }

    @Test
    void testDisplayNameShowsTheNameOnly() {
        final Location somewhere = new Location("Somewhere", null, null, 0.0, 0.0);
        assertEquals("Somewhere", somewhere.displayName());
    }

    @Test
    void testNameIsTrimmed() {
        final Location padded = new Location("  Toronto  ", "", "", 0.0, 0.0);
        assertEquals("Toronto", padded.getName());
    }

    @Test
    void testEmptyNameIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Location("   ", "", "", 0.0, 0.0));
    }

    @Test
    void testMissingNameIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Location(null, "", "", 0.0, 0.0));
    }

    @Test
    void testLatitudeOutOfRangeIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Location("Here", "", "", 91.0, 0.0));
    }

    @Test
    void testLongitudeOutOfRangeIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Location("Here", "", "", 0.0, -181.0));
    }

    @Test
    void testTheSameCityIsEqual() {
        assertEquals(toronto(), toronto());
        assertEquals(toronto().hashCode(), toronto().hashCode());
    }

    @Test
    void testTwoDifferentCitiesAreNotEqual() {
        final Location paris = new Location("Paris", "", "France", 48.85, 2.35);
        assertNotEquals(toronto(), paris);
    }

    @Test
    void testACityIsEqualToItself() {
        final Location toronto = toronto();
        assertEquals(toronto, toronto);
    }

    @Test
    void testSomethingElseIsNotACity() {
        assertNotEquals("Toronto", toronto());
        assertNotEquals(null, toronto());
    }

    @Test
    void testDifferentCoordinatesAreDifferentCities() {
        final Location other = new Location("Toronto", "Ontario", "Canada",
                43.70012, -79.4163);
        assertNotEquals(toronto(), other);
    }

    @Test
    void testToStringShowsTheCity() {
        assertEquals("Location{Toronto - Ontario, Canada}", toronto().toString());
    }
}
