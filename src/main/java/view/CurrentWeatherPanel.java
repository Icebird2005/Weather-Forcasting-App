package view;

import java.awt.Component;
import java.awt.Font;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import interface_adapter.current_weather.CurrentWeatherState;
import interface_adapter.current_weather.CurrentWeatherViewModel;

/**
 * The View for the weather right now.
 */
public class CurrentWeatherPanel extends JPanel implements PropertyChangeListener {

    private static final int PADDING = 16;
    private static final int BIG_FONT = 40;
    private static final int SMALL_FONT = 13;

    private final JLabel cityLabel = new JLabel(" ");
    private final JLabel temperatureLabel = new JLabel(" ");
    private final JLabel conditionLabel = new JLabel(" ");
    private final JLabel detailsLabel = new JLabel(" ");
    private final JLabel errorLabel = new JLabel(" ");

    /**
     * Creates the panel.
     * @param viewModel the view model to listen to
     */
    public CurrentWeatherPanel(CurrentWeatherViewModel viewModel) {
        viewModel.addPropertyChangeListener(this);

        this.cityLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, SMALL_FONT + 1));
        this.temperatureLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, BIG_FONT));
        this.conditionLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, SMALL_FONT + 3));
        this.detailsLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, SMALL_FONT));
        this.errorLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, SMALL_FONT));

        this.cityLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        this.temperatureLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        this.conditionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        this.detailsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        this.errorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        this.setOpaque(false);
        this.setBorder(new EmptyBorder(PADDING, PADDING, PADDING, PADDING));

        this.add(Box.createVerticalGlue());
        this.add(this.cityLabel);
        this.add(Box.createVerticalStrut(4));
        this.add(this.temperatureLabel);
        this.add(Box.createVerticalStrut(4));
        this.add(this.conditionLabel);
        this.add(Box.createVerticalStrut(12));
        this.add(this.detailsLabel);
        this.add(Box.createVerticalStrut(8));
        this.add(this.errorLabel);
        this.add(Box.createVerticalGlue());
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {
        final CurrentWeatherState state = (CurrentWeatherState) event.getNewValue();
        SwingUtilities.invokeLater(() -> showState(state));
    }

    private void showState(CurrentWeatherState state) {
        this.cityLabel.setText(" ");
        this.temperatureLabel.setText(" ");
        this.conditionLabel.setText(" ");
        this.detailsLabel.setText(" ");
        this.errorLabel.setText(" ");

        if (!state.getErrorMessage().isEmpty()) {
            this.errorLabel.setText(state.getErrorMessage());
        }
        else {
            this.cityLabel.setText(state.getCityText());
            this.temperatureLabel.setText(state.getTemperatureText());
            this.conditionLabel.setText(state.getConditionText());
            this.detailsLabel.setText(state.getFeelsLikeText()
                    + "     " + state.getHumidityText()
                    + "     " + state.getWindText());
        }
    }
}
