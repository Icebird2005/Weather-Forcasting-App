package interface_adapter;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UnitViewModelTest {

    @Test
    void testItStartsInCelsiusAndKilometresPerHour() {
        final UnitSettings settings = new UnitViewModel().getState();

        assertEquals(TemperatureUnit.CELSIUS, settings.getTemperature());
        assertEquals(SpeedUnit.KILOMETRES_PER_HOUR, settings.getSpeed());
    }

    @Test
    void testSelectingTellsTheListenersOnlyWhenItChanges() {
        final UnitViewModel viewModel = new UnitViewModel();
        final int[] told = {0};
        viewModel.addPropertyChangeListener(event -> told[0] = told[0] + 1);

        viewModel.selectTemperature(TemperatureUnit.CELSIUS);
        viewModel.selectSpeed(SpeedUnit.KILOMETRES_PER_HOUR);
        assertEquals(0, told[0]);

        viewModel.selectTemperature(TemperatureUnit.FAHRENHEIT);
        viewModel.selectTemperature(TemperatureUnit.FAHRENHEIT);
        viewModel.selectSpeed(SpeedUnit.MILES_PER_HOUR);
        assertEquals(2, told[0]);
    }

    @Test
    void testTheTwoUnitsAreChosenSeparately() {
        final UnitViewModel viewModel = new UnitViewModel();

        viewModel.selectTemperature(TemperatureUnit.FAHRENHEIT);
        assertEquals(TemperatureUnit.FAHRENHEIT, viewModel.getState().getTemperature());
        assertEquals(SpeedUnit.KILOMETRES_PER_HOUR, viewModel.getState().getSpeed());

        viewModel.selectSpeed(SpeedUnit.MILES_PER_HOUR);
        viewModel.selectTemperature(TemperatureUnit.CELSIUS);
        assertEquals(TemperatureUnit.CELSIUS, viewModel.getState().getTemperature());
        assertEquals(SpeedUnit.MILES_PER_HOUR, viewModel.getState().getSpeed());
    }

    @Test
    void testTheConversions() {
        assertEquals(212.0, TemperatureUnit.FAHRENHEIT.convert(100.0), 0.0001);
        assertEquals(32.0, TemperatureUnit.FAHRENHEIT.convert(0.0), 0.0001);
        assertEquals(-5.0, TemperatureUnit.CELSIUS.convert(-5.0), 0.0001);
        assertEquals(62.1371, SpeedUnit.MILES_PER_HOUR.convert(100.0), 0.0001);
        assertEquals(100.0, SpeedUnit.KILOMETRES_PER_HOUR.convert(100.0), 0.0001);
    }
}
