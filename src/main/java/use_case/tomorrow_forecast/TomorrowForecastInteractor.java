package use_case.tomorrow_forecast;

import entity.DailyForecast;
import use_case.RemoteServiceException;

/**
 * The Tomorrow Forecast Interactor.
 */
public class TomorrowForecastInteractor implements TomorrowForecastInputBoundary {

    private static final String FAILURE_MESSAGE = "Can't reach the forecast. Try again.";

    private final TomorrowForecastDataAccessInterface dataAccess;
    private final TomorrowForecastOutputBoundary presenter;

    /**
     * Creates the interactor.
     * @param dataAccess the place the forecast comes from
     * @param presenter the presenter to tell
     */
    public TomorrowForecastInteractor(TomorrowForecastDataAccessInterface dataAccess,
                                      TomorrowForecastOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(TomorrowForecastInputData inputData) {
        try {
            final DailyForecast forecast =
                    this.dataAccess.getTomorrowForecast(inputData.getCity().toLocation());
            this.presenter.prepareSuccessView(new TomorrowForecastOutputData(
                    forecast.getDay(),
                    forecast.getMinTemperature(),
                    forecast.getMaxTemperature(),
                    forecast.getPrecipitationProbability(),
                    forecast.getWindSpeed(),
                    forecast.getCondition().getLabel(),
                    forecast.getAdvice()));
        }
        catch (RemoteServiceException problem) {
            this.presenter.prepareFailView(FAILURE_MESSAGE);
        }
    }
}
