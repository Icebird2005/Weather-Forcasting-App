package data_access;

import java.util.List;

import entity.Location;
import org.junit.jupiter.api.Test;

import use_case.RemoteServiceException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChainedCitySuggestionDataAccessObjectTest {

    private static final Location TORONTO =
            new Location("Toronto", "Ontario", "Canada", 43.70011, -79.4163);

    @Test
    void testTheChainAnswerIsPassedOn() throws RemoteServiceException {
        final ChainedCitySuggestionDataAccessObject dataAccess =
                new ChainedCitySuggestionDataAccessObject(
                        new RecordingHandler(List.of(TORONTO)));

        final List<Location> found = dataAccess.suggest("tor", 5);

        assertEquals(1, found.size());
        assertEquals("Toronto", found.get(0).getName());
    }

    @Test
    void testNoAnswerBecomesAnEmptyList() throws RemoteServiceException {
        final ChainedCitySuggestionDataAccessObject dataAccess =
                new ChainedCitySuggestionDataAccessObject(new RecordingHandler(List.of()));

        assertTrue(dataAccess.suggest("zzzz", 5).isEmpty());
    }
}
