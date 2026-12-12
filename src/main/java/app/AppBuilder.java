package app;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JFrame;
import javax.swing.SwingWorker;
import javax.swing.WindowConstants;

import data_access.AliasSuggestionHandler;
import data_access.CachingJsonClient;
import data_access.ChainedCitySuggestionDataAccessObject;
import data_access.CityIndex;
import data_access.CityIndexLoader;
import data_access.FileDefaultCityDataAccessObject;
import data_access.HttpClient;
import data_access.HttpJsonClient;
import data_access.LocalIndexSuggestionHandler;
import data_access.OpenMeteoGeocodingDataAccessObject;
import data_access.OpenMeteoWeatherDataAccessObject;
import data_access.RemoteGeocodingSuggestionHandler;
import data_access.SuggestionHandler;
import interface_adapter.UnitViewModel;
import interface_adapter.current_weather.CurrentWeatherController;
import interface_adapter.current_weather.CurrentWeatherPresenter;
import interface_adapter.current_weather.CurrentWeatherViewModel;
import interface_adapter.save_default_city.SaveDefaultCityController;
import interface_adapter.save_default_city.SaveDefaultCityPresenter;
import interface_adapter.search_city.SearchCityController;
import interface_adapter.search_city.SearchCityPresenter;
import interface_adapter.search_city.SearchCityViewModel;
import interface_adapter.tomorrow_forecast.TomorrowForecastController;
import interface_adapter.tomorrow_forecast.TomorrowForecastPresenter;
import interface_adapter.tomorrow_forecast.TomorrowForecastViewModel;
import use_case.CityData;
import use_case.current_weather.CurrentWeatherDataAccessInterface;
import use_case.current_weather.CurrentWeatherInputBoundary;
import use_case.current_weather.CurrentWeatherInteractor;
import use_case.current_weather.CurrentWeatherOutputBoundary;
import use_case.save_default_city.SaveDefaultCityDataAccessInterface;
import use_case.save_default_city.SaveDefaultCityInputBoundary;
import use_case.save_default_city.SaveDefaultCityInteractor;
import use_case.save_default_city.SaveDefaultCityOutputBoundary;
import use_case.search_city.SearchCityDataAccessInterface;
import use_case.search_city.SearchCityInputBoundary;
import use_case.search_city.SearchCityInteractor;
import use_case.search_city.SearchCityOutputBoundary;
import use_case.tomorrow_forecast.TomorrowForecastDataAccessInterface;
import use_case.tomorrow_forecast.TomorrowForecastInputBoundary;
import use_case.tomorrow_forecast.TomorrowForecastInteractor;
import use_case.tomorrow_forecast.TomorrowForecastOutputBoundary;
import view.CurrentWeatherPanel;
import view.DefaultCityPanel;
import view.MainView;
import view.SearchPanel;
import view.ThemeTogglePanel;
import view.TomorrowPanel;
import view.UnitTogglePanel;

/**
 * The composition root of the application.
 * <p>
 * Each use case adds one {@code add...View()} method and one
 * {@code add...UseCase()} method. This class is the only place that knows all
 * of the concrete classes, which is the role Clean Architecture gives to the
 * "main component".
 */
public class AppBuilder {

    private static final String DEFAULT_CITY_FILE = "data/default-city.json";

    private final HttpClient httpClient = new CachingJsonClient(new HttpJsonClient());

    private final UnitViewModel unitViewModel = new UnitViewModel();

    private MainView mainView;
    private SearchCityViewModel searchCityViewModel;
    private SearchPanel searchPanel;
    private CurrentWeatherViewModel currentWeatherViewModel;
    private CurrentWeatherController currentWeatherController;
    private TomorrowForecastViewModel tomorrowForecastViewModel;
    private TomorrowForecastController tomorrowForecastController;
    private DefaultCityPanel defaultCityPanel;
    private SaveDefaultCityController saveDefaultCityController;

    /**
     * Adds the main window.
     * @return this builder
     */
    public AppBuilder addMainView() {
        this.mainView = new MainView();
        return this;
    }

    /**
     * Adds the theme switch to the title bar of the window. From then on the
     * window follows the operating system's dark or light mode, or the time of day.
     * @return this builder
     */
    public AppBuilder addThemeToggleView() {
        this.mainView.setThemeToggle(new ThemeTogglePanel());
        return this;
    }

    /**
     * Adds the unit switch to the title bar of the window.
     * @return this builder
     */
    public AppBuilder addUnitToggleView() {
        this.mainView.setUnitToggle(new UnitTogglePanel(this.unitViewModel));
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
        final CurrentWeatherPanel panel = new CurrentWeatherPanel(this.currentWeatherViewModel);
        this.mainView.setArea(MainView.Area.CURRENT, panel);
        return this;
    }

    /**
     * Adds the tomorrow view to the window.
     * @return this builder
     */
    public AppBuilder addTomorrowForecastView() {
        this.tomorrowForecastViewModel = new TomorrowForecastViewModel();
        final TomorrowPanel panel = new TomorrowPanel(this.tomorrowForecastViewModel);
        this.mainView.setArea(MainView.Area.TOMORROW, panel);
        return this;
    }

    /**
     * Adds the default city view to the bottom of the window.
     * @return this builder
     */
    public AppBuilder addDefaultCityView() {
        this.defaultCityPanel = new DefaultCityPanel(this.currentWeatherViewModel);
        this.mainView.setArea(MainView.Area.DEFAULT_CITY, this.defaultCityPanel);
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
                new CurrentWeatherPresenter(this.currentWeatherViewModel, this.unitViewModel);
        final CurrentWeatherInputBoundary interactor =
                new CurrentWeatherInteractor(dataAccess, presenter);

        this.currentWeatherController = new CurrentWeatherController(interactor);
        return this;
    }

    /**
     * Adds the Tomorrow Use Case to the application.
     * @return this builder
     */
    public AppBuilder addTomorrowForecastUseCase() {
        final TomorrowForecastDataAccessInterface dataAccess =
                new OpenMeteoWeatherDataAccessObject(this.httpClient);

        final TomorrowForecastOutputBoundary presenter =
                new TomorrowForecastPresenter(this.tomorrowForecastViewModel, this.unitViewModel);
        final TomorrowForecastInputBoundary interactor =
                new TomorrowForecastInteractor(dataAccess, presenter);

        this.tomorrowForecastController = new TomorrowForecastController(interactor);
        return this;
    }

    /**
     * Adds the Saved City Use Case to the application, and tells the search box
     * and the default city button who to call.
     * @return this builder
     */
    public AppBuilder addSaveDefaultCityUseCase() {
        final SaveDefaultCityDataAccessInterface dataAccess =
                new FileDefaultCityDataAccessObject(DEFAULT_CITY_FILE);

        final SaveDefaultCityOutputBoundary presenter = new SaveDefaultCityPresenter(this::showCity);
        final SaveDefaultCityInputBoundary interactor =
                new SaveDefaultCityInteractor(dataAccess, presenter);

        this.saveDefaultCityController = new SaveDefaultCityController(interactor);
        this.defaultCityPanel.setSaveDefaultCityController(this.saveDefaultCityController);
        this.searchPanel.setCityChosenListener(this::showCity);
        return this;
    }

    /**
     * Opens on the remembered city, in the background so the window is not held up.
     * The window calls this itself once it is on screen, so the start up cannot
     * forget it.
     */
    private void restoreDefaultCity() {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                saveDefaultCityController.load();
                return null;
            }
        }.execute();
    }

    /**
     * Creates the application window.
     * @return the application frame
     */
    public JFrame build() {
        final JFrame application = new JFrame("Weather");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        application.setContentPane(this.mainView);
        application.addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent event) {
                restoreDefaultCity();
            }
        });
        return application;
    }

    private void showCity(CityData city) {
        this.currentWeatherController.execute(city);
        this.tomorrowForecastController.execute(city);
    }
}
