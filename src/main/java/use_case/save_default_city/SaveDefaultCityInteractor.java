package use_case.save_default_city;

import java.io.IOException;
import java.util.Optional;

import entity.Location;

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
            this.dataAccess.saveDefaultCity(inputData.getLocation());
        }
        catch (IOException problem) {
            this.presenter.prepareFailView(SAVE_FAILURE);
        }
    }

    @Override
    public void load() {
        Optional<Location> city = Optional.empty();
        try {
            city = this.dataAccess.getDefaultCity();
        }
        catch (IOException problem) {
            city = Optional.empty();
        }
        this.presenter.prepareLoadedView(new SaveDefaultCityOutputData(city));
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
