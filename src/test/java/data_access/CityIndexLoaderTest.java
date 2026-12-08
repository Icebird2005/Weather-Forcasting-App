package data_access;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import entity.Location;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CityIndexLoaderTest {

    private static CityIndex load(String rows) throws IOException {
        final String data = "# id\tname\tregion\tcountry\tlatitude\tlongitude\tpopulation\n" + rows;
        return CityIndexLoader.load(new ByteArrayInputStream(data.getBytes(StandardCharsets.UTF_8)));
    }

    private static String row(long id, String name, String region, String country,
                              double latitude, double longitude, long population) {
        return id + "\t" + name + "\t" + region + "\t" + country + "\t"
                + latitude + "\t" + longitude + "\t" + population + "\n";
    }

    @Test
    void testReadsTheRows() throws IOException {
        final CityIndex index = load(
                row(6167865L, "Toronto", "Ontario", "Canada", 43.70011, -79.4163, 2794356L));

        final List<Location> found = index.startingWith("tor", 5);
        assertEquals(1, found.size());
        assertEquals("Toronto", found.get(0).getName());
        assertEquals("Toronto - Ontario, Canada", found.get(0).displayName());
    }

    @Test
    void testBrokenRowIsSkipped() throws IOException {
        final CityIndex index = load("this is not a row\n"
                + row(6167865L, "Toronto", "Ontario", "Canada", 43.7, -79.4, 2794356L));

        assertEquals(1, index.startingWith("tor", 5).size());
    }

    @Test
    void testPrefixIgnoresCapitalsAndAccents() throws IOException {
        final CityIndex index = load(
                row(1L, "São Paulo", "São Paulo", "Brazil", -23.5, -46.6, 10000000L));

        assertEquals(1, index.startingWith("sao", 5).size());
        assertEquals(1, index.startingWith("SAO", 5).size());
    }

    @Test
    void testLimitIsRespected() throws IOException {
        final CityIndex index = load(
                row(1L, "Toronto", "", "Canada", 43.7, -79.4, 1L)
                        + row(2L, "Torino", "", "Italy", 45.0, 7.6, 2L)
                        + row(3L, "Torun", "", "Poland", 53.0, 18.6, 3L));

        assertEquals(2, index.startingWith("tor", 2).size());
        assertEquals(3, index.startingWith("tor", 10).size());
    }

    @Test
    void testBiggestCityComesFirst() throws IOException {
        final CityIndex index = load(
                row(1L, "Torbalı", "Izmir", "Turkey", 38.1, 27.3, 100L)
                        + row(2L, "Toronto", "Ontario", "Canada", 43.7, -79.4, 2794356L)
                        + row(3L, "Torino", "Piemonte", "Italy", 45.0, 7.6, 870000L));

        final List<Location> found = index.startingWith("tor", 3);

        assertEquals("Toronto", found.get(0).getName());
        assertEquals("Torino", found.get(1).getName());
        assertEquals("Torbalı", found.get(2).getName());
    }

    @Test
    void testEmptyPrefixFindsNothing() throws IOException {
        final CityIndex index = load(row(1L, "Toronto", "", "Canada", 43.7, -79.4, 1L));

        assertTrue(index.startingWith("", 5).isEmpty());
        assertTrue(index.startingWith("zzz", 5).isEmpty());
    }

    @Test
    void testTheBundledListCanBeRead() {
        final CityIndex index = CityIndexLoader.load();

        assertFalse(index.startingWith("tor", 5).isEmpty());
    }

    @Test
    void testAnEmptyListIsAllowed() throws IOException {
        final CityIndex index = CityIndexLoader.load(
                new ByteArrayInputStream(new byte[0]));

        assertTrue(index.startingWith("tor", 5).isEmpty());
    }

    @Test
    void testAStreamThatCannotBeReadIsReported() {
        assertThrows(IOException.class, () -> CityIndexLoader.load(new BrokenStream()));
    }

    /**
     * A stream that fails, as a half-copied file would.
     */
    private static final class BrokenStream extends InputStream {

        @Override
        public int read() throws IOException {
            throw new IOException("The file cannot be read");
        }
    }
}
