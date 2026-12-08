package data_access;

import java.util.List;

import entity.Location;
import org.junit.jupiter.api.Test;

import use_case.RemoteServiceException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OpenMeteoGeocodingDataAccessObjectTest {

    private static final String ONE_CITY = "{\"results\":[{\"id\":6167865,\"name\":\"Toronto\","
            + "\"latitude\":43.70011,\"longitude\":-79.4163,"
            + "\"country\":\"Canada\",\"admin1\":\"Ontario\"}]}";

    @Test
    void testSearchReadsTheCity() throws RemoteServiceException {
        final OpenMeteoGeocodingDataAccessObject dataAccess =
                new OpenMeteoGeocodingDataAccessObject(new FakeClient(ONE_CITY));
        final List<Location> found = dataAccess.search("Toronto", 8);

        assertEquals(1, found.size());
        assertEquals("Toronto - Ontario, Canada", found.get(0).displayName());
        assertEquals(43.70011, found.get(0).getLatitude(), 0.00001);
        assertEquals(-79.4163, found.get(0).getLongitude(), 0.00001);
    }

    @Test
    void testSearchAsksForTheRightAddress() throws RemoteServiceException {
        final FakeClient client = new FakeClient(ONE_CITY);
        new OpenMeteoGeocodingDataAccessObject(client).search("New York", 8);

        assertTrue(client.requestedUrl.contains("name=New%20York"));
        assertTrue(client.requestedUrl.contains("count=8"));
        assertTrue(client.requestedUrl.contains("language=en"));
    }

    @Test
    void testNoResultsMeansAnEmptyList() throws RemoteServiceException {
        final OpenMeteoGeocodingDataAccessObject dataAccess =
                new OpenMeteoGeocodingDataAccessObject(new FakeClient("{\"generationtime_ms\":0.1}"));
        assertTrue(dataAccess.search("zzzz", 8).isEmpty());
    }

    @Test
    void testBrokenAnswerIsReported() {
        final OpenMeteoGeocodingDataAccessObject dataAccess =
                new OpenMeteoGeocodingDataAccessObject(new FakeClient("not json"));
        assertThrows(RemoteServiceException.class, () -> dataAccess.search("Toronto", 8));
    }

    /**
     * A client that answers with a fixed body and remembers the address.
     */
    private static final class FakeClient implements HttpClient {

        private final String answer;
        private String requestedUrl;

        private FakeClient(String answer) {
            this.answer = answer;
        }

        @Override
        public String get(String url) {
            this.requestedUrl = url;
            return this.answer;
        }
    }
}
