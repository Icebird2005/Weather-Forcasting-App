package entity;

/**
 * What the sky is doing. The numbers are the WMO weather codes that
 * Open-Meteo uses.
 */
public enum WeatherCondition {

    CLEAR("Clear"),
    PARTLY_CLOUDY("Partly cloudy"),
    CLOUDY("Cloudy"),
    FOG("Fog"),
    DRIZZLE("Drizzle"),
    RAIN("Rain"),
    SNOW("Snow"),
    THUNDERSTORM("Thunderstorm"),
    UNKNOWN("Unknown");

    private final String label;

    WeatherCondition(String label) {
        this.label = label;
    }

    public String getLabel() {
        return this.label;
    }

    /**
     * Turns a WMO weather code into a condition. A code we do not know becomes
     * UNKNOWN instead of throwing, so a new code cannot break the app.
     * @param code the WMO weather code
     * @return the condition
     */
    public static WeatherCondition fromCode(int code) {
        final WeatherCondition condition;
        if (code == 0) {
            condition = CLEAR;
        }
        else if (code == 1 || code == 2) {
            condition = PARTLY_CLOUDY;
        }
        else if (code == 3) {
            condition = CLOUDY;
        }
        else if (code == 45 || code == 48) {
            condition = FOG;
        }
        else if (code >= 51 && code <= 57) {
            condition = DRIZZLE;
        }
        else if (code >= 61 && code <= 67) {
            condition = RAIN;
        }
        else if (code >= 71 && code <= 77) {
            condition = SNOW;
        }
        else if (code >= 80 && code <= 82) {
            condition = RAIN;
        }
        else if (code == 85 || code == 86) {
            condition = SNOW;
        }
        else if (code >= 95) {
            condition = THUNDERSTORM;
        }
        else {
            condition = UNKNOWN;
        }
        return condition;
    }
}
