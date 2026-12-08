package data_access;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import entity.Location;
import org.junit.jupiter.api.Test;

import use_case.RemoteServiceException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LocalIndexSuggestionHandlerTest {

    private static final Location TORONTO =
            new Location(1L, "Toronto", "Ontario", "Canada", 43.7, -79.4);

    @Test
    void testAnswersFromTheLocalList() throws RemoteServiceException {
        final RecordingHandler next = new RecordingHandler(Collections.emptyList());
        final LocalIndexSuggestionHandler handler =
                new LocalIndexSuggestionHandler(new CityIndex(Arrays.asList(TORONTO)));
        handler.setNext(next);

        final List<Location> found = handler.handle("tor", 5).orElse(Collections.emptyList());

        assertEquals(1, found.size());
        assertEquals("Toronto", found.get(0).getName());
        assertFalse(next.wasAsked());
    }

    @Test
    void testAsksTheNextStepWhenNothingMatches() throws RemoteServiceException {
        final Location berlin = new Location(2L, "Berlin", "", "Germany", 52.5, 13.4);
        final RecordingHandler next = new RecordingHandler(Collections.singletonList(berlin));
        final LocalIndexSuggestionHandler handler =
                new LocalIndexSuggestionHandler(new CityIndex(Arrays.asList(TORONTO)));
        handler.setNext(next);

        final List<Location> found = handler.handle("ber", 5).orElse(Collections.emptyList());

        assertEquals("Berlin", found.get(0).getName());
        assertTrue(next.wasAsked());
    }

    @Test
    void testOneLetterGoesStraightToTheNextStep() throws RemoteServiceException {
        final RecordingHandler next = new RecordingHandler(Collections.emptyList());
        final LocalIndexSuggestionHandler handler =
                new LocalIndexSuggestionHandler(new CityIndex(Arrays.asList(TORONTO)));
        handler.setNext(next);

        assertFalse(handler.handle("t", 5).isPresent());
        assertTrue(next.wasAsked());
    }
}
