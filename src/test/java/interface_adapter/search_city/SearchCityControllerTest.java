package interface_adapter.search_city;

import org.junit.jupiter.api.Test;

import use_case.search_city.SearchCityInputBoundary;
import use_case.search_city.SearchCityInputData;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SearchCityControllerTest {

    @Test
    void testTheTypedTextIsPassedToTheUseCase() {
        final RecordingInteractor interactor = new RecordingInteractor();

        new SearchCityController(interactor).execute("tor");

        assertEquals("tor", interactor.getAskedQuery());
    }

    /**
     * A use case that remembers what it was asked.
     */
    private static final class RecordingInteractor implements SearchCityInputBoundary {

        private String askedQuery;

        @Override
        public void execute(SearchCityInputData inputData) {
            this.askedQuery = inputData.getQuery();
        }

        private String getAskedQuery() {
            return this.askedQuery;
        }
    }
}
