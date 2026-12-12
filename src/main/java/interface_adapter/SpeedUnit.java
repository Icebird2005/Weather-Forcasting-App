package interface_adapter;

/**
 * The units a speed can be shown in.
 * The use cases always work in kilometres per hour; this only decides how the
 * number is worded for the person looking at the screen.
 */
public enum SpeedUnit {
    KILOMETRES_PER_HOUR("km/h", 1.0),
    MILES_PER_HOUR("mph", 0.621371);

    private final String symbol;
    private final double factor;

    SpeedUnit(String symbol, double factor) {
        this.symbol = symbol;
        this.factor = factor;
    }

    /**
     * Converts a speed.
     * @param kilometresPerHour the speed in kilometres per hour
     * @return the speed in this unit
     */
    public double convert(double kilometresPerHour) {
        return kilometresPerHour * this.factor;
    }

    public String getSymbol() {
        return this.symbol;
    }
}
