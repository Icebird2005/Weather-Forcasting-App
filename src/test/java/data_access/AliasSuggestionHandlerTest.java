package data_access;

import java.util.Collections;
import java.util.List;

import entity.Location;
import org.junit.jupiter.api.Test;

import use_case.RemoteServiceException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AliasSuggestionHandlerTest {

    private static final Location NEW_YORK =
            new Location(5128581L, "New York", "New York", "United States", 40.7, -74.0);

    @Test
    void testShortNameFindsTheCity() throws RemoteServiceException {
        final AliasSuggestionHandler handler = new AliasSuggestionHandler(
                new CityIndex(Collections.singletonList(NEW_YORK)),
                Collections.singletonMap("nyc", "new york"));

        final List<Location> found = handler.handle("NYC", 5).orElse(Collections.emptyList());

        assertEquals("New York", found.get(0).getName());
    }

    @Test
    void testUnknownShortNameAsksTheNextStep() throws RemoteServiceException {
        final RecordingHandler next = new RecordingHandler(Collections.emptyList());
        final AliasSuggestionHandler handler = new AliasSuggestionHandler(
                new CityIndex(Collections.singletonList(NEW_YORK)),
                Collections.singletonMap("nyc", "new york"));
        handler.setNext(next);

        assertFalse(handler.handle("paris", 5).isPresent());
        assertTrue(next.wasAsked());
    }

    @Test
    void testTheBuiltInShortNamesWork() throws RemoteServiceException {
        final CityIndex index = new CityIndex(java.util.List.of(
                new Location(5128581L, "New York", "New York", "United States", 40.7, -74.0),
                new Location(1819729L, "Hong Kong", "", "Hong Kong", 22.3, 114.2)));
        final AliasSuggestionHandler handler = new AliasSuggestionHandler(index);

        assertEquals("New York", handler.handle("nyc", 5).orElseThrow().get(0).getName());
        assertEquals("Hong Kong", handler.handle("hk", 5).orElseThrow().get(0).getName());
    }

    @Test
    void testShortNameWithNoCityAsksTheNextStep() throws RemoteServiceException {
        final RecordingHandler next = new RecordingHandler(Collections.emptyList());
        final AliasSuggestionHandler handler = new AliasSuggestionHandler(
                new CityIndex(Collections.singletonList(NEW_YORK)),
                Collections.singletonMap("xyz", "nowhere"));
        handler.setNext(next);

        assertFalse(handler.handle("xyz", 5).isPresent());
        assertTrue(next.wasAsked());
    }
}
