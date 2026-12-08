package use_case.current_weather;

import entity.WeatherSnapshot;

/**
 * The weather right now.
 */
public class CurrentWeatherOutputData {

    private final WeatherSnapshot snapshot;

    /**
     * Creates the output data.
     * @param snapshot the weather right now
     */
    public CurrentWeatherOutputData(WeatherSnapshot snapshot) {
        this.snapshot = snapshot;
    }

    public WeatherSnapshot getSnapshot() {
        return this.snapshot;
    }
}
