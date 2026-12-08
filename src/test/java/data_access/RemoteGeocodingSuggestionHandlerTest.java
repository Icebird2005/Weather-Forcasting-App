package data_access;

import java.util.Collections;
import java.util.List;

import entity.Location;
import org.junit.jupiter.api.Test;

import use_case.RemoteServiceException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RemoteGeocodingSuggestionHandlerTest {

    private static final String ONE_CITY = "{\"results\":[{\"id\":6167865,\"name\":\"Toronto\","
            + "\"latitude\":43.70011,\"longitude\":-79.4163,"
            + "\"country\":\"Canada\",\"admin1\":\"Ontario\"}]}";

    @Test
    void testReturnsWhatTheApiFound() throws RemoteServiceException {
        final RemoteGeocodingSuggestionHandler handler =
                new RemoteGeocodingSuggestionHandler(geocodingAnsweringWith(ONE_CITY));

        final List<Location> found = handler.handle("Toronto", 5).orElse(Collections.emptyList());

        assertEquals(1, found.size());
        assertEquals("Toronto", found.get(0).getName());
    }

    @Test
    void testAsksTheNextStepWhenTheApiFindsNothing() throws RemoteServiceException {
        final RecordingHandler next = new RecordingHandler(Collections.emptyList());
        final RemoteGeocodingSuggestionHandler handler =
                new RemoteGeocodingSuggestionHandler(geocodingAnsweringWith("{}"));
        handler.setNext(next);

        assertFalse(handler.handle("zzzz", 5).isPresent());
        assertTrue(next.wasAsked());
    }

    private static OpenMeteoGeocodingDataAccessObject geocodingAnsweringWith(String answer) {
        return new OpenMeteoGeocodingDataAccessObject(new FakeHttpClient(answer));
    }
}
