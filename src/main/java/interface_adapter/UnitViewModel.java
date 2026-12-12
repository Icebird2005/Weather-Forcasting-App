package interface_adapter;

/**
 * The View Model for the unit switches. It remembers which units are chosen
 * and tells everyone who listens when either of them changes.
 */
public class UnitViewModel extends ViewModel<UnitSettings> {

    /**
     * Creates the view model, starting in degrees Celsius and km/h.
     */
    public UnitViewModel() {
        setState(UnitSettings.metric());
    }

    /**
     * Switches the temperature unit. Nothing happens when it is already chosen.
     * @param unit the unit to show temperatures in
     */
    public void selectTemperature(TemperatureUnit unit) {
        if (unit != getState().getTemperature()) {
            setState(getState().withTemperature(unit));
            firePropertyChanged();
        }
    }

    /**
     * Switches the speed unit. Nothing happens when it is already chosen.
     * @param unit the unit to show speeds in
     */
    public void selectSpeed(SpeedUnit unit) {
        if (unit != getState().getSpeed()) {
            setState(getState().withSpeed(unit));
            firePropertyChanged();
        }
    }
}
