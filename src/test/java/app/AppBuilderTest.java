package app;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Builds the whole object graph without opening a window, so it also runs on a
 * machine with no screen.
 * <p>
 * This does not replace a real demo, but it does fail when a use case is added
 * without the view it needs, which is the mistake that is easiest to make in the
 * composition root.
 */
class AppBuilderTest {

    @Test
    void testTheWholeGraphCanBeBuilt() {
        assertDoesNotThrow(() -> new AppBuilder()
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
                .addSaveDefaultCityUseCase());
    }

    @Test
    void testAViewNeedsTheWindowFirst() {
        assertThrows(NullPointerException.class, () -> new AppBuilder().addSearchCityView());
    }

    @Test
    void testTheDefaultCityUseCaseNeedsItsViewFirst() {
        final AppBuilder builder = new AppBuilder()
                .addMainView()
                .addSearchCityView()
                .addCurrentWeatherView()
                .addTomorrowForecastView()
                .addSearchCityUseCase()
                .addCurrentWeatherUseCase()
                .addTomorrowForecastUseCase();

        assertThrows(NullPointerException.class, builder::addSaveDefaultCityUseCase);
    }
}
