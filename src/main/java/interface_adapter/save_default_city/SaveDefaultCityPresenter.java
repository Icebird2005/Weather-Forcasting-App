package interface_adapter.save_default_city;

import interface_adapter.CityChosenListener;
import use_case.save_default_city.SaveDefaultCityOutputBoundary;
import use_case.save_default_city.SaveDefaultCityOutputData;

/**
 * The Presenter for the Saved City Use Case.
 * <p>
 * This use case has no screen of its own. When the remembered city is read at
 * start up, the presenter tells the same listener the search box uses, so the
 * two weather cards fill in as if the user had picked the city.
 */
public class SaveDefaultCityPresenter implements SaveDefaultCityOutputBoundary {

    private final CityChosenListener cityChosen;

    /**
     * Creates the presenter.
     * @param cityChosen what to tell when a city is read
     */
    public SaveDefaultCityPresenter(CityChosenListener cityChosen) {
        this.cityChosen = cityChosen;
    }

    @Override
    public void prepareLoadedView(SaveDefaultCityOutputData outputData) {
        outputData.getCity().ifPresent(this.cityChosen::cityChosen);
    }

    @Override
    public void prepareFailView(String error) {
        // There is no screen for this use case, so there is nowhere to show this.
    }
}
