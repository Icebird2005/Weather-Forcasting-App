package interface_adapter.search_city;

import interface_adapter.ViewModel;

/**
 * The View Model for the Search View.
 */
public class SearchCityViewModel extends ViewModel<SearchCityState> {

    /**
     * Creates the view model.
     */
    public SearchCityViewModel() {
        super("search");
        setState(new SearchCityState());
    }
}
