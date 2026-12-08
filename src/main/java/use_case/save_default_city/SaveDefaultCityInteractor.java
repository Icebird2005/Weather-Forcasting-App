package use_case.save_default_city;

import java.io.IOException;
import java.util.Optional;

import entity.Location;
import use_case.CityData;

/**
 * The Save Default City Interactor.
 */
public class SaveDefaultCityInteractor implements SaveDefaultCityInputBoundary {

    private static final String SAVE_FAILURE = "Your city could not be saved.";
    private static final String CLEAR_FAILURE = "Your default city could not be cleared.";

    private final SaveDefaultCityDataAccessInterface dataAccess;
    private final SaveDefaultCityOutputBoundary presenter;

    /**
     * Creates the interactor.
     * @param dataAccess the place the city is remembered
     * @param presenter the presenter to tell
     */
    public SaveDefaultCityInteractor(SaveDefaultCityDataAccessInterface dataAccess,
                                     SaveDefaultCityOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void save(SaveDefaultCityInputData inputData) {
        try {
            this.dataAccess.saveDefaultCity(inputData.getCity().toLocation());
        }
        catch (IOException problem) {
            this.presenter.prepareFailView(SAVE_FAILURE);
        }
    }

    @Override
    public void load() {
        Optional<Location> remembered = Optional.empty();
        try {
            remembered = this.dataAccess.getDefaultCity();
        }
        catch (IOException problem) {
            remembered = Optional.empty();
        }
        this.presenter.prepareLoadedView(
                new SaveDefaultCityOutputData(remembered.map(CityData::of)));
    }

    @Override
    public void clear() {
        try {
            this.dataAccess.clearDefaultCity();
        }
        catch (IOException problem) {
            this.presenter.prepareFailView(CLEAR_FAILURE);
        }
    }
}
