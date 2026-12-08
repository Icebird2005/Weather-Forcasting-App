package interface_adapter.search_city;

import use_case.search_city.CitySuggestionsOutputData;
import use_case.search_city.SearchCityOutputBoundary;

/**
 * The Presenter for the Search City Use Case.
 */
public class SearchCityPresenter implements SearchCityOutputBoundary {

    private final SearchCityViewModel viewModel;

    /**
     * Creates the presenter.
     * @param viewModel the view model to update
     */
    public SearchCityPresenter(SearchCityViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(CitySuggestionsOutputData outputData) {
        final SearchCityState state = new SearchCityState();
        state.setQuery(outputData.getQuery());
        state.setSuggestions(outputData.getSuggestions());
        this.viewModel.setState(state);
        this.viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String error) {
        final SearchCityState state = new SearchCityState();
        state.setErrorMessage(error);
        this.viewModel.setState(state);
        this.viewModel.firePropertyChanged();
    }
}
