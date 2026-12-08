package view;

import java.awt.FlowLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import entity.Location;
import interface_adapter.current_weather.CurrentWeatherState;
import interface_adapter.current_weather.CurrentWeatherViewModel;
import interface_adapter.save_default_city.SaveDefaultCityController;

/**
 * The View for the default city. The button remembers the city that is on the
 * current weather card, so the app can open on it next time.
 */
public class DefaultCityPanel extends JPanel implements PropertyChangeListener {

    private static final String BUTTON_LABEL = "Save as default city";

    private final JButton saveButton = new JButton(BUTTON_LABEL);
    private final JLabel statusLabel = new JLabel(" ");

    private SaveDefaultCityController controller;
    private Location currentCity;

    /**
     * Creates the panel.
     * @param viewModel the card to watch, to know which city is on screen
     */
    public DefaultCityPanel(CurrentWeatherViewModel viewModel) {
        viewModel.addPropertyChangeListener(this);

        this.saveButton.setEnabled(false);
        this.saveButton.addActionListener(event -> save());

        this.setLayout(new FlowLayout(FlowLayout.CENTER, 12, 8));
        this.setOpaque(false);
        this.add(this.saveButton);
        this.add(this.statusLabel);
    }

    /**
     * Gives the panel the controller it should call.
     * @param controller the controller to call
     */
    public void setSaveDefaultCityController(SaveDefaultCityController controller) {
        this.controller = controller;
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {
        final CurrentWeatherState state = (CurrentWeatherState) event.getNewValue();
        SwingUtilities.invokeLater(() -> showState(state));
    }

    private void showState(CurrentWeatherState state) {
        this.currentCity = state.getLocation();
        this.saveButton.setEnabled(this.currentCity != null);
        this.statusLabel.setText(" ");
    }

    private void save() {
        if (this.currentCity != null && this.controller != null) {
            this.controller.save(this.currentCity);
            this.statusLabel.setText("Saved as default city: " + this.currentCity.displayName());
        }
    }
}
