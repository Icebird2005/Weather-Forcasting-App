package interface_adapter;

/**
 * The units a temperature can be shown in.
 * The use cases always work in degrees Celsius; this only decides how the
 * number is worded for the person looking at the screen.
 */
public enum TemperatureUnit {
    CELSIUS("\u00B0C"),
    FAHRENHEIT("\u00B0F");

    private static final double RATIO = 9.0 / 5.0;
    private static final double OFFSET = 32.0;

    private final String symbol;

    TemperatureUnit(String symbol) {
        this.symbol = symbol;
    }

    /**
     * Converts a temperature.
     * @param celsius the temperature in degrees Celsius
     * @return the temperature in this unit
     */
    public double convert(double celsius) {
        final double result;
        if (this == FAHRENHEIT) {
            result = celsius * RATIO + OFFSET;
        }
        else {
            result = celsius;
        }
        return result;
    }

    public String getSymbol() {
        return this.symbol;
    }
}
