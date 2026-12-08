package use_case.search_city;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import entity.Location;
import org.junit.jupiter.api.Test;

import use_case.RemoteServiceException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class SearchCityInteractorTest {

    private static final Location TORONTO =
            new Location(1L, "Toronto", "Ontario", "Canada", 43.7, -79.4);
    private static final Location TORINO =
            new Location(2L, "Torino", "", "Italy", 45.0, 7.6);

    @Test
    void testFindsCitiesForTheTypedText() {
        final FakeDataAccess dataAccess = new FakeDataAccess(Arrays.asList(TORONTO, TORINO));

        final SearchCityOutputBoundary presenter = new SearchCityOutputBoundary() {
            @Override
            public void prepareSuccessView(CitySuggestionsOutputData outputData) {
                assertEquals("tor", outputData.getQuery());
                assertEquals(2, outputData.getSuggestions().size());
                assertEquals(8, dataAccess.getLimit());
            }

            @Override
            public void prepareFailView(String error) {
                fail("Failure is not expected.");
            }
        };

        new SearchCityInteractor(dataAccess, presenter).execute(new SearchCityInputData("tor"));
    }

    @Test
    void testTheSameCityIsOnlyShownOnce() {
        final FakeDataAccess dataAccess = new FakeDataAccess(Arrays.asList(TORONTO, TORONTO));

        final SearchCityOutputBoundary presenter = new SearchCityOutputBoundary() {
            @Override
            public void prepareSuccessView(CitySuggestionsOutputData outputData) {
                assertEquals(1, outputData.getSuggestions().size());
            }

            @Override
            public void prepareFailView(String error) {
                fail("Failure is not expected.");
            }
        };

        new SearchCityInteractor(dataAccess, presenter).execute(new SearchCityInputData("tor"));
    }

    @Test
    void testShortTextIsNotSentToTheLookup() {
        final FakeDataAccess dataAccess = new FakeDataAccess(Collections.emptyList());

        final SearchCityOutputBoundary presenter = new SearchCityOutputBoundary() {
            @Override
            public void prepareSuccessView(CitySuggestionsOutputData outputData) {
                assertTrue(outputData.getSuggestions().isEmpty());
            }

            @Override
            public void prepareFailView(String error) {
                fail("Failure is not expected.");
            }
        };

        new SearchCityInteractor(dataAccess, presenter).execute(new SearchCityInputData("t"));

        assertFalse(dataAccess.wasAsked());
    }

    @Test
    void testMissingTextIsHandled() {
        final FakeDataAccess dataAccess = new FakeDataAccess(Collections.emptyList());

        final SearchCityOutputBoundary presenter = new SearchCityOutputBoundary() {
            @Override
            public void prepareSuccessView(CitySuggestionsOutputData outputData) {
                assertEquals("", outputData.getQuery());
            }

            @Override
            public void prepareFailView(String error) {
                fail("Failure is not expected.");
            }
        };

        new SearchCityInteractor(dataAccess, presenter).execute(new SearchCityInputData(null));

        assertFalse(dataAccess.wasAsked());
    }

    @Test
    void testFailureShowsAMessage() {
        final FakeDataAccess dataAccess = new FakeDataAccess(Collections.emptyList(), true);

        final SearchCityOutputBoundary presenter = new SearchCityOutputBoundary() {
            @Override
            public void prepareSuccessView(CitySuggestionsOutputData outputData) {
                fail("Success is not expected.");
            }

            @Override
            public void prepareFailView(String error) {
                assertTrue(error.contains("Can't reach"));
            }
        };

        new SearchCityInteractor(dataAccess, presenter).execute(new SearchCityInputData("toronto"));
    }

    /**
     * A lookup that gives a fixed answer, or fails when asked to.
     */
    private static final class FakeDataAccess implements SearchCityDataAccessInterface {

        private final List<Location> answer;
        private final boolean fails;
        private boolean asked;
        private int limit;

        private FakeDataAccess(List<Location> answer) {
            this(answer, false);
        }

        private FakeDataAccess(List<Location> answer, boolean fails) {
            this.answer = answer;
            this.fails = fails;
        }

        @Override
        public List<Location> suggest(String query, int limit) throws RemoteServiceException {
            this.asked = true;
            this.limit = limit;
            if (this.fails) {
                throw new RemoteServiceException("The service is down");
            }
            return this.answer;
        }

        private boolean wasAsked() {
            return this.asked;
        }

        private int getLimit() {
            return this.limit;
        }
    }
}
