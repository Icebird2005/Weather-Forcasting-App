package interface_adapter;

/**
 * The units the user picked, one for temperature and one for speed.
 * They are chosen separately, so any pair is allowed.
 */
public final class UnitSettings {

    private final TemperatureUnit temperature;
    private final SpeedUnit speed;

    /**
     * Creates the settings.
     * @param temperature the unit for temperatures
     * @param speed the unit for speeds
     */
    public UnitSettings(TemperatureUnit temperature, SpeedUnit speed) {
        this.temperature = temperature;
        this.speed = speed;
    }

    /**
     * The settings every start begins with.
     * @return degrees Celsius and kilometres per hour
     */
    public static UnitSettings metric() {
        return new UnitSettings(TemperatureUnit.CELSIUS, SpeedUnit.KILOMETRES_PER_HOUR);
    }

    /**
     * The same settings with another temperature unit.
     * @param newTemperature the temperature unit to use
     * @return the new settings
     */
    public UnitSettings withTemperature(TemperatureUnit newTemperature) {
        return new UnitSettings(newTemperature, this.speed);
    }

    /**
     * The same settings with another speed unit.
     * @param newSpeed the speed unit to use
     * @return the new settings
     */
    public UnitSettings withSpeed(SpeedUnit newSpeed) {
        return new UnitSettings(this.temperature, newSpeed);
    }

    public TemperatureUnit getTemperature() {
        return this.temperature;
    }

    public SpeedUnit getSpeed() {
        return this.speed;
    }
}
