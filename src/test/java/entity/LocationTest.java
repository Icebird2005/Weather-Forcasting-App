package entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LocationTest {

    private static Location toronto() {
        return new Location(6167865L, "Toronto", "Ontario", "Canada", 43.70011, -79.4163);
    }

    @Test
    void testDisplayNameShowsRegionAndCountry() {
        assertEquals("Toronto - Ontario, Canada", toronto().displayName());
    }

    @Test
    void testDisplayNameLeavesOutAnEmptyRegion() {
        final Location berlin = new Location(2950159L, "Berlin", "", "Germany", 52.52, 13.405);
        assertEquals("Berlin, Germany", berlin.displayName());
    }

    @Test
    void testDisplayNameShowsTheNameOnly() {
        final Location somewhere = new Location(1L, "Somewhere", null, null, 0.0, 0.0);
        assertEquals("Somewhere", somewhere.displayName());
    }

    @Test
    void testNameIsTrimmed() {
        final Location padded = new Location(1L, "  Toronto  ", "", "", 0.0, 0.0);
        assertEquals("Toronto", padded.getName());
    }

    @Test
    void testEmptyNameIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Location(1L, "   ", "", "", 0.0, 0.0));
    }

    @Test
    void testMissingNameIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Location(1L, null, "", "", 0.0, 0.0));
    }

    @Test
    void testLatitudeOutOfRangeIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Location(1L, "Here", "", "", 91.0, 0.0));
    }

    @Test
    void testLongitudeOutOfRangeIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Location(1L, "Here", "", "", 0.0, -181.0));
    }

    @Test
    void testTheSameCityIsEqual() {
        assertEquals(toronto(), toronto());
        assertEquals(toronto().hashCode(), toronto().hashCode());
    }

    @Test
    void testTwoDifferentCitiesAreNotEqual() {
        final Location paris = new Location(2988507L, "Paris", "", "France", 48.85, 2.35);
        assertNotEquals(toronto(), paris);
    }
}
