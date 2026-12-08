package app;

import javax.swing.JFrame;
import javax.swing.WindowConstants;

import data_access.AliasSuggestionHandler;
import data_access.CachingJsonClient;
import data_access.ChainedCitySuggestionDataAccessObject;
import data_access.CityIndex;
import data_access.CityIndexLoader;
import data_access.HttpClient;
import data_access.HttpJsonClient;
import data_access.LocalIndexSuggestionHandler;
import data_access.OpenMeteoGeocodingDataAccessObject;
import data_access.OpenMeteoWeatherDataAccessObject;
import data_access.RemoteGeocodingSuggestionHandler;
import data_access.SuggestionHandler;
import interface_adapter.current_weather.CurrentWeatherController;
import interface_adapter.current_weather.CurrentWeatherPresenter;
import interface_adapter.current_weather.CurrentWeatherViewModel;
import interface_adapter.search_city.SearchCityController;
import interface_adapter.search_city.SearchCityPresenter;
import interface_adapter.search_city.SearchCityViewModel;
import interface_adapter.tomorrow_forecast.TomorrowForecastController;
import interface_adapter.tomorrow_forecast.TomorrowForecastPresenter;
import interface_adapter.tomorrow_forecast.TomorrowForecastViewModel;
import use_case.current_weather.CurrentWeatherDataAccessInterface;
import use_case.current_weather.CurrentWeatherInputBoundary;
import use_case.current_weather.CurrentWeatherInteractor;
import use_case.current_weather.CurrentWeatherOutputBoundary;
import use_case.search_city.SearchCityDataAccessInterface;
import use_case.search_city.SearchCityInputBoundary;
import use_case.search_city.SearchCityInteractor;
import use_case.search_city.SearchCityOutputBoundary;
import use_case.tomorrow_forecast.TomorrowForecastDataAccessInterface;
import use_case.tomorrow_forecast.TomorrowForecastInputBoundary;
import use_case.tomorrow_forecast.TomorrowForecastInteractor;
import use_case.tomorrow_forecast.TomorrowForecastOutputBoundary;
import view.CurrentWeatherPanel;
import view.MainView;
import view.SearchPanel;
import view.TomorrowPanel;

/**
 * The composition root of the application.
 * <p>
 * Each use case adds one {@code add...View()} method and one
 * {@code add...UseCase()} method. This class is the only place that knows all
 * of the concrete classes, which is the role Clean Architecture gives to the
 * "main component".
 */
public class AppBuilder {

    private final HttpClient httpClient = new CachingJsonClient(new HttpJsonClient());

    private MainView mainView;
    private SearchCityViewModel searchCityViewModel;
    private SearchPanel searchPanel;
    private CurrentWeatherViewModel currentWeatherViewModel;
    private CurrentWeatherPanel currentWeatherPanel;
    private CurrentWeatherController currentWeatherController;
    private TomorrowForecastViewModel tomorrowForecastViewModel;
    private TomorrowPanel tomorrowPanel;
    private TomorrowForecastController tomorrowForecastController;

    /**
     * Adds the main window.
     * @return this builder
     */
    public AppBuilder addMainView() {
        this.mainView = new MainView();
        return this;
    }

    /**
     * Adds the search view to the search area of the window.
     * @return this builder
     */
    public AppBuilder addSearchCityView() {
        this.searchCityViewModel = new SearchCityViewModel();
        this.searchPanel = new SearchPanel(this.searchCityViewModel);
        this.mainView.setArea(MainView.Area.SEARCH, this.searchPanel);
        return this;
    }

    /**
     * Adds the current weather view to the window.
     * @return this builder
     */
    public AppBuilder addCurrentWeatherView() {
        this.currentWeatherViewModel = new CurrentWeatherViewModel();
        this.currentWeatherPanel = new CurrentWeatherPanel(this.currentWeatherViewModel);
        this.mainView.setArea(MainView.Area.CURRENT, this.currentWeatherPanel);
        return this;
    }

    /**
     * Adds the tomorrow view to the window.
     * @return this builder
     */
    public AppBuilder addTomorrowForecastView() {
        this.tomorrowForecastViewModel = new TomorrowForecastViewModel();
        this.tomorrowPanel = new TomorrowPanel(this.tomorrowForecastViewModel);
        this.mainView.setArea(MainView.Area.TOMORROW, this.tomorrowPanel);
        return this;
    }

    /**
     * Adds the Search City Use Case to the application.
     * @return this builder
     */
    public AppBuilder addSearchCityUseCase() {
        final CityIndex index = CityIndexLoader.load();

        final SuggestionHandler local = new LocalIndexSuggestionHandler(index);
        final SuggestionHandler shortNames = new AliasSuggestionHandler(index);
        final SuggestionHandler remote = new RemoteGeocodingSuggestionHandler(
                new OpenMeteoGeocodingDataAccessObject(this.httpClient));
        local.setNext(shortNames);
        shortNames.setNext(remote);

        final SearchCityDataAccessInterface dataAccess =
                new ChainedCitySuggestionDataAccessObject(local);

        final SearchCityOutputBoundary presenter = new SearchCityPresenter(this.searchCityViewModel);
        final SearchCityInputBoundary interactor = new SearchCityInteractor(dataAccess, presenter);

        final SearchCityController controller = new SearchCityController(interactor);
        this.searchPanel.setSearchCityController(controller);
        return this;
    }

    /**
     * Adds the Current Weather Use Case to the application.
     * @return this builder
     */
    public AppBuilder addCurrentWeatherUseCase() {
        final CurrentWeatherDataAccessInterface dataAccess =
                new OpenMeteoWeatherDataAccessObject(this.httpClient);

        final CurrentWeatherOutputBoundary presenter =
                new CurrentWeatherPresenter(this.currentWeatherViewModel);
        final CurrentWeatherInputBoundary interactor =
                new CurrentWeatherInteractor(dataAccess, presenter);

        this.currentWeatherController = new CurrentWeatherController(interactor);
        return this;
    }

    /**
     * Adds the Tomorrow Use Case to the application, and tells the search box
     * who to call when the user picks a city.
     * @return this builder
     */
    public AppBuilder addTomorrowForecastUseCase() {
        final TomorrowForecastDataAccessInterface dataAccess =
                new OpenMeteoWeatherDataAccessObject(this.httpClient);

        final TomorrowForecastOutputBoundary presenter =
                new TomorrowForecastPresenter(this.tomorrowForecastViewModel);
        final TomorrowForecastInputBoundary interactor =
                new TomorrowForecastInteractor(dataAccess, presenter);

        this.tomorrowForecastController = new TomorrowForecastController(interactor);
        this.searchPanel.setCityChosenListener(location -> {
            this.currentWeatherController.execute(location);
            this.tomorrowForecastController.execute(location);
        });
        return this;
    }

    /**
     * Creates the application window.
     * @return the application frame
     */
    public JFrame build() {
        final JFrame application = new JFrame("Weather");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        application.setContentPane(this.mainView);
        return application;
    }
}
