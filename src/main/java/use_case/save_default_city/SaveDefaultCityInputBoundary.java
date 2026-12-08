package use_case.save_default_city;

/**
 * Starts the saved city use case.
 */
public interface SaveDefaultCityInputBoundary {

    /**
     * Remembers a city, so the app can open on it next time.
     * @param inputData the city the user picked
     */
    void save(SaveDefaultCityInputData inputData);

    /**
     * Reads the remembered city, if there is one.
     */
    void load();

    /**
     * Forgets the remembered city, so the app opens empty next time.
     */
    void clear();
}
