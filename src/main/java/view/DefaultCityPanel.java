package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.function.Supplier;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import interface_adapter.current_weather.CurrentWeatherState;
import interface_adapter.current_weather.CurrentWeatherViewModel;
import interface_adapter.save_default_city.SaveDefaultCityController;
import use_case.CityData;

/**
 * The View for the default city. The button remembers the city that is on the
 * current weather card, so the app can open on it next time.
 */
public class DefaultCityPanel extends RoundedCardPanel implements PropertyChangeListener {

    private static final String SAVE_LABEL = "Save as default city";
    private static final String CLEAR_LABEL = "Clear default city";

    private final RoundedButton saveButton = new RoundedButton(SAVE_LABEL, RoundedButton.Variant.PRIMARY);
    private final RoundedButton clearButton = new RoundedButton(CLEAR_LABEL, RoundedButton.Variant.SECONDARY);
    private final JLabel statusLabel = new JLabel(" ");

    private SaveDefaultCityController controller;
    private CityData currentCity;
    private Supplier<Color> statusColor = WeatherTheme::textMuted;

    /**
     * Creates the panel.
     * @param viewModel the card to watch, to know which city is on screen
     */
    public DefaultCityPanel(CurrentWeatherViewModel viewModel) {
        viewModel.addPropertyChangeListener(this);

        this.setArc(WeatherTheme.PILL_ARC);
        this.setSolidFill(WeatherTheme::cardBg, WeatherTheme::cardBorder);
        this.setLayout(new BorderLayout());

        this.saveButton.setEnabled(false);
        this.saveButton.addActionListener(event -> save());
        this.clearButton.addActionListener(event -> clear());

        this.statusLabel.setFont(WeatherTheme.font(Font.PLAIN, 13));
        WeatherTheme.bind(() -> this.statusLabel.setForeground(this.statusColor.get()));
        this.statusLabel.setText("Select a city to save it as your default startup location.");

        final JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(this.clearButton);
        buttons.add(this.saveButton);

        final JPanel content = new JPanel(new BorderLayout(16, 0));
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(10, 16, 10, 12));
        content.add(this.statusLabel, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.EAST);

        this.add(content, BorderLayout.CENTER);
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
        this.currentCity = state.getCity();
        this.saveButton.setEnabled(this.currentCity != null);
        this.showStatusColor(WeatherTheme::textMuted);
        if (this.currentCity != null) {
            this.statusLabel.setText("Ready to save " + this.currentCity.getName() + " as default.");
        }
        else {
            this.statusLabel.setText("Select a city to save it as your default startup location.");
        }
    }

    private void showStatusColor(Supplier<Color> color) {
        this.statusColor = color;
        this.statusLabel.setForeground(color.get());
    }

    private void save() {
        if (this.currentCity != null && this.controller != null) {
            this.controller.save(this.currentCity);
            this.showStatusColor(WeatherTheme::successText);
            this.statusLabel.setText("Saved as default city: " + this.currentCity.displayName());
        }
    }

    private void clear() {
        if (this.controller != null) {
            this.controller.clear();
            this.showStatusColor(WeatherTheme::textSecondary);
            this.statusLabel.setText("Default city cleared.");
        }
    }
}
