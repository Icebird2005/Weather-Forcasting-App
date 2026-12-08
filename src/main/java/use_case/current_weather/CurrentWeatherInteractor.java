package use_case.current_weather;

import entity.WeatherSnapshot;
import use_case.CityData;
import use_case.RemoteServiceException;

/**
 * The Current Weather Interactor.
 */
public class CurrentWeatherInteractor implements CurrentWeatherInputBoundary {

    private static final String FAILURE_MESSAGE =
            "Can't reach the weather service. Try again.";

    private final CurrentWeatherDataAccessInterface dataAccess;
    private final CurrentWeatherOutputBoundary presenter;

    /**
     * Creates the interactor.
     * @param dataAccess the place the weather comes from
     * @param presenter the presenter to tell
     */
    public CurrentWeatherInteractor(CurrentWeatherDataAccessInterface dataAccess,
                                    CurrentWeatherOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(CurrentWeatherInputData inputData) {
        try {
            final WeatherSnapshot snapshot =
                    this.dataAccess.getCurrentWeather(inputData.getCity().toLocation());
            this.presenter.prepareSuccessView(new CurrentWeatherOutputData(
                    CityData.of(snapshot.getLocation()),
                    snapshot.getTemperature(),
                    snapshot.getFeelsLike(),
                    snapshot.getHumidity(),
                    snapshot.getWindSpeed(),
                    snapshot.getCondition().getLabel()));
        }
        catch (RemoteServiceException problem) {
            this.presenter.prepareFailView(FAILURE_MESSAGE);
        }
    }
}
