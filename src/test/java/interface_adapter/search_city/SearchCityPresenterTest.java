package interface_adapter.search_city;

import java.util.List;

import entity.Location;
import org.junit.jupiter.api.Test;

import use_case.CityData;
import use_case.search_city.CitySuggestionsOutputData;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SearchCityPresenterTest {

    private static final CityData TORONTO = CityData.of(
            new Location(6167865L, "Toronto", "Ontario", "Canada", 43.70011, -79.4163));

    @Test
    void testTheMatchesAreShown() {
        final SearchCityViewModel viewModel = new SearchCityViewModel();

        new SearchCityPresenter(viewModel)
                .prepareSuccessView(new CitySuggestionsOutputData("tor", List.of(TORONTO)));

        final SearchCityState state = viewModel.getState();
        assertEquals("tor", state.getQuery());
        assertEquals(1, state.getSuggestions().size());
        assertEquals("Toronto - Ontario, Canada", state.getSuggestions().get(0).displayName());
        assertEquals("", state.getErrorMessage());
    }

    @Test
    void testNoMatchesIsNotAnError() {
        final SearchCityViewModel viewModel = new SearchCityViewModel();

        new SearchCityPresenter(viewModel)
                .prepareSuccessView(new CitySuggestionsOutputData("zzzz", List.of()));

        final SearchCityState state = viewModel.getState();
        assertTrue(state.getSuggestions().isEmpty());
        assertEquals("", state.getErrorMessage());
        assertEquals("zzzz", state.getQuery());
    }

    @Test
    void testAFailureShowsTheMessageAndClearsTheList() {
        final SearchCityViewModel viewModel = new SearchCityViewModel();
        final SearchCityPresenter presenter = new SearchCityPresenter(viewModel);
        presenter.prepareSuccessView(new CitySuggestionsOutputData("tor", List.of(TORONTO)));

        presenter.prepareFailView("Can't reach the city lookup. Check your connection.");

        final SearchCityState state = viewModel.getState();
        assertTrue(state.getSuggestions().isEmpty());
        assertEquals("Can't reach the city lookup. Check your connection.", state.getErrorMessage());
    }

    @Test
    void testTheViewIsToldTwice() {
        final SearchCityViewModel viewModel = new SearchCityViewModel();
        final int[] told = {0};
        viewModel.addPropertyChangeListener(event -> told[0] = told[0] + 1);
        final SearchCityPresenter presenter = new SearchCityPresenter(viewModel);

        presenter.prepareSuccessView(new CitySuggestionsOutputData("tor", List.of(TORONTO)));
        presenter.prepareFailView("Something went wrong");

        assertEquals(2, told[0]);
    }
}
