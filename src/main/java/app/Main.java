package app;

import javax.swing.JFrame;

/**
 * The entry point: builds the application and shows it.
 */
public final class Main {

    private Main() {
        // Utility class: not instantiable.
    }

    /**
     * Starts the application.
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        final AppBuilder appBuilder = new AppBuilder();
        final JFrame application = appBuilder
                .addMainView()
                .addThemeToggleView()
                .addUnitToggleView()
                .addSearchCityView()
                .addCurrentWeatherView()
                .addTomorrowForecastView()
                .addDefaultCityView()
                .addSearchCityUseCase()
                .addCurrentWeatherUseCase()
                .addTomorrowForecastUseCase()
                .addSaveDefaultCityUseCase()
                .build();

        application.pack();
        application.setLocationRelativeTo(null);
        application.setVisible(true);
    }
}
