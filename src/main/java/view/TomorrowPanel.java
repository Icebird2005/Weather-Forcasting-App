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

import interface_adapter.tomorrow_forecast.TomorrowForecastState;
import interface_adapter.tomorrow_forecast.TomorrowForecastViewModel;

/**
 * The View for the weather tomorrow.
 */
public class TomorrowPanel extends JPanel implements PropertyChangeListener {

    private static final int PADDING = 16;
    private static final int BIG_FONT = 32;
    private static final int SMALL_FONT = 13;

    private final JLabel dayLabel = new JLabel(" ");
    private final JLabel temperatureLabel = new JLabel(" ");
    private final JLabel conditionLabel = new JLabel(" ");
    private final JLabel detailsLabel = new JLabel(" ");
    private final JLabel adviceLabel = new JLabel(" ");
    private final JLabel errorLabel = new JLabel(" ");

    /**
     * Creates the panel.
     * @param viewModel the view model to listen to
     */
    public TomorrowPanel(TomorrowForecastViewModel viewModel) {
        viewModel.addPropertyChangeListener(this);

        this.dayLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, SMALL_FONT + 1));
        this.temperatureLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, BIG_FONT));
        this.conditionLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, SMALL_FONT + 3));
        this.detailsLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, SMALL_FONT));
        this.adviceLabel.setFont(new Font(Font.SANS_SERIF, Font.ITALIC, SMALL_FONT + 1));
        this.errorLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, SMALL_FONT));

        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        this.setOpaque(false);
        this.setBorder(new EmptyBorder(PADDING, PADDING, PADDING, PADDING));

        this.add(Box.createVerticalGlue());
        addLine(this, this.dayLabel, 4);
        addLine(this, this.temperatureLabel, 4);
        addLine(this, this.conditionLabel, 12);
        addLine(this, this.detailsLabel, 10);
        addLine(this, this.adviceLabel, 8);
        addLine(this, this.errorLabel, 0);
        this.add(Box.createVerticalGlue());
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {
        final TomorrowForecastState state = (TomorrowForecastState) event.getNewValue();
        SwingUtilities.invokeLater(() -> showState(state));
    }

    private static void addLine(JPanel panel, JLabel label, int spaceAfter) {
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(label);
        if (spaceAfter > 0) {
            panel.add(Box.createVerticalStrut(spaceAfter));
        }
    }

    private void showState(TomorrowForecastState state) {
        this.dayLabel.setText(" ");
        this.temperatureLabel.setText(" ");
        this.conditionLabel.setText(" ");
        this.detailsLabel.setText(" ");
        this.adviceLabel.setText(" ");
        this.errorLabel.setText(" ");

        if (!state.getErrorMessage().isEmpty()) {
            this.errorLabel.setText(state.getErrorMessage());
        }
        else {
            this.dayLabel.setText(state.getDayText());
            this.temperatureLabel.setText(state.getTemperatureText());
            this.conditionLabel.setText(state.getConditionText());
            this.detailsLabel.setText(state.getPrecipitationText()
                    + "     " + state.getWindText());
            this.adviceLabel.setText(state.getAdviceText());
        }
    }
}
