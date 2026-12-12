package view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.geom.RoundRectangle2D;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import interface_adapter.current_weather.CurrentWeatherState;
import interface_adapter.current_weather.CurrentWeatherViewModel;

/**
 * The View for the weather right now, rendered as an adaptive hero card.
 */
public class CurrentWeatherPanel extends RoundedCardPanel implements PropertyChangeListener {

    private static final String CARD_EMPTY = "EMPTY";
    private static final String CARD_ERROR = "ERROR";
    private static final String CARD_WEATHER = "WEATHER";

    private static final int CARD_PADDING = 24;

    private final CardLayout cards = new CardLayout();
    private final JPanel container = new JPanel(this.cards);

    private final JLabel cityTitleLabel = new JLabel(" ");
    private final JLabel regionSubtitleLabel = new JLabel(" ");
    private final JLabel weatherIconLabel = new JLabel();
    private final JLabel temperatureLabel = new JLabel(" ");
    private final JLabel conditionLabel = new JLabel(" ");
    private final JLabel feelsLikeValueLabel = new JLabel(" ");
    private final JLabel humidityValueLabel = new JLabel(" ");
    private final JLabel windValueLabel = new JLabel(" ");
    private final JLabel errorLabel = new JLabel(" ");
    private CurrentWeatherState lastState;

    /**
     * Creates the panel.
     * @param viewModel the view model to listen to
     */
    public CurrentWeatherPanel(CurrentWeatherViewModel viewModel) {
        viewModel.addPropertyChangeListener(this);

        this.setLayout(new BorderLayout());
        this.setSolidFill(WeatherTheme::cardBg, WeatherTheme::cardBorder);

        this.container.setOpaque(false);
        this.container.add(createEmptyCard(), CARD_EMPTY);
        this.container.add(createErrorCard(), CARD_ERROR);
        this.container.add(createWeatherCard(), CARD_WEATHER);
        this.add(this.container, BorderLayout.CENTER);

        this.cards.show(this.container, CARD_EMPTY);

        WeatherTheme.bind(() -> {
            if (this.lastState != null) {
                showState(this.lastState);
            }
        });
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {
        final CurrentWeatherState state = (CurrentWeatherState) event.getNewValue();
        SwingUtilities.invokeLater(() -> showState(state));
    }

    private JPanel createEmptyCard() {
        final JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(CARD_PADDING, CARD_PADDING, CARD_PADDING, CARD_PADDING));

        final JLabel icon = new JLabel(WeatherIcon.forCondition("", 64, false));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        final JLabel title = new JLabel("No city selected");
        title.setFont(WeatherTheme.font(Font.BOLD, 17));
        WeatherTheme.bindForeground(title, WeatherTheme::textPrimary);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        final JLabel subtitle = new JLabel(
                "<html><div style='text-align:center;'>Search for a city above to view<br>"
                        + "live temperature and conditions.</div></html>",
                SwingConstants.CENTER);
        subtitle.setFont(WeatherTheme.font(Font.PLAIN, 13));
        WeatherTheme.bindForeground(subtitle, WeatherTheme::textMuted);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(Box.createVerticalGlue());
        panel.add(icon);
        panel.add(Box.createVerticalStrut(14));
        panel.add(title);
        panel.add(Box.createVerticalStrut(6));
        panel.add(subtitle);
        panel.add(Box.createVerticalGlue());
        return panel;
    }

    private JPanel createErrorCard() {
        final JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(CARD_PADDING, CARD_PADDING, CARD_PADDING, CARD_PADDING));

        final JLabel icon = new JLabel(WeatherIcon.themed(WeatherIcon.Kind.ALERT, 44, WeatherTheme::errorText));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        final JLabel title = new JLabel("Unable to load weather");
        title.setFont(WeatherTheme.font(Font.BOLD, 16));
        WeatherTheme.bindForeground(title, WeatherTheme::errorText);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        this.errorLabel.setFont(WeatherTheme.font(Font.PLAIN, 13));
        WeatherTheme.bindForeground(this.errorLabel, WeatherTheme::textSecondary);
        this.errorLabel.setHorizontalAlignment(SwingConstants.CENTER);
        this.errorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(Box.createVerticalGlue());
        panel.add(icon);
        panel.add(Box.createVerticalStrut(12));
        panel.add(title);
        panel.add(Box.createVerticalStrut(6));
        panel.add(this.errorLabel);
        panel.add(Box.createVerticalGlue());
        return panel;
    }

    private JPanel createWeatherCard() {
        final JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(CARD_PADDING, CARD_PADDING, CARD_PADDING, CARD_PADDING));

        panel.add(createHeaderSection(), BorderLayout.NORTH);
        panel.add(createHeroSection(), BorderLayout.CENTER);
        panel.add(createMetricsRow(), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createHeaderSection() {
        final JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        final JPanel badgeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        badgeRow.setOpaque(false);
        badgeRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        badgeRow.add(createPillBadge("CURRENT WEATHER"));

        this.cityTitleLabel.setFont(WeatherTheme.font(Font.BOLD, 22));
        this.cityTitleLabel.setForeground(Color.WHITE);
        this.cityTitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        this.regionSubtitleLabel.setFont(WeatherTheme.font(Font.PLAIN, 13));
        this.regionSubtitleLabel.setForeground(WeatherTheme.WHITE_TRANSLUCENT_MED);
        this.regionSubtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(badgeRow);
        header.add(Box.createVerticalStrut(12));
        header.add(this.cityTitleLabel);
        header.add(Box.createVerticalStrut(2));
        header.add(this.regionSubtitleLabel);
        return header;
    }

    private JPanel createHeroSection() {
        final JPanel hero = new JPanel(new BorderLayout(16, 0));
        hero.setOpaque(false);

        this.weatherIconLabel.setVerticalAlignment(SwingConstants.CENTER);

        final JPanel tempStack = new JPanel();
        tempStack.setOpaque(false);
        tempStack.setLayout(new BoxLayout(tempStack, BoxLayout.Y_AXIS));

        this.temperatureLabel.setFont(WeatherTheme.font(Font.BOLD, 50));
        this.temperatureLabel.setForeground(Color.WHITE);
        this.temperatureLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        this.conditionLabel.setFont(WeatherTheme.font(Font.PLAIN, 17));
        this.conditionLabel.setForeground(WeatherTheme.WHITE_TRANSLUCENT_STRONG);
        this.conditionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        tempStack.add(Box.createVerticalGlue());
        tempStack.add(this.temperatureLabel);
        tempStack.add(Box.createVerticalStrut(2));
        tempStack.add(this.conditionLabel);
        tempStack.add(Box.createVerticalGlue());

        hero.add(this.weatherIconLabel, BorderLayout.WEST);
        hero.add(tempStack, BorderLayout.CENTER);
        return hero;
    }

    private JPanel createMetricsRow() {
        final JPanel row = new JPanel(new GridLayout(1, 3, 10, 0));
        row.setOpaque(false);

        row.add(createMetricTile(WeatherIcon.Kind.THERMOMETER, "FEELS LIKE", this.feelsLikeValueLabel));
        row.add(createMetricTile(WeatherIcon.Kind.DROPLET, "HUMIDITY", this.humidityValueLabel));
        row.add(createMetricTile(WeatherIcon.Kind.WIND, "WIND", this.windValueLabel));
        return row;
    }

    private static JPanel createMetricTile(WeatherIcon.Kind iconKind, String title, JLabel valueLabel) {
        final RoundedCardPanel tile = new RoundedCardPanel();
        tile.setShowShadow(false);
        tile.setArc(WeatherTheme.TILE_ARC);
        tile.setSolidFill(WeatherTheme.WHITE_GLASS_FILL, WeatherTheme.WHITE_GLASS_BORDER);
        tile.setLayout(new BoxLayout(tile, BoxLayout.Y_AXIS));
        tile.setBorder(new EmptyBorder(10, 12, 10, 12));

        final JLabel titleLabel = new JLabel(title,
                WeatherIcon.of(iconKind, 14, WeatherTheme.WHITE_TRANSLUCENT_MED),
                SwingConstants.LEFT);
        titleLabel.setIconTextGap(6);
        titleLabel.setFont(WeatherTheme.font(Font.BOLD, 10));
        titleLabel.setForeground(WeatherTheme.WHITE_TRANSLUCENT_MED);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        valueLabel.setFont(WeatherTheme.font(Font.BOLD, 15));
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        tile.add(titleLabel);
        tile.add(Box.createVerticalStrut(6));
        tile.add(valueLabel);
        return tile;
    }

    private static JLabel createPillBadge(String text) {
        final JLabel badge = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics graphics) {
                final Graphics2D g2 = (Graphics2D) graphics.create();
                try {
                    WeatherTheme.applyQualityHints(g2);
                    g2.setColor(WeatherTheme.WHITE_GLASS_FILL);
                    g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 12, 12));
                }
                finally {
                    g2.dispose();
                }
                super.paintComponent(graphics);
            }
        };
        badge.setFont(WeatherTheme.font(Font.BOLD, 10));
        badge.setForeground(WeatherTheme.WHITE_TRANSLUCENT_STRONG);
        badge.setBorder(new EmptyBorder(4, 10, 4, 10));
        badge.setOpaque(false);
        return badge;
    }

    private void showState(CurrentWeatherState state) {
        this.lastState = state;
        if (!state.getErrorMessage().isEmpty()) {
            this.setSolidFill(WeatherTheme::errorBg, WeatherTheme::errorBorder);
            this.errorLabel.setText("<html><div style='text-align:center;'>"
                    + escapeHtml(state.getErrorMessage()) + "</div></html>");
            this.cards.show(this.container, CARD_ERROR);
            return;
        }

        if (state.getCityText().isEmpty()) {
            this.setSolidFill(WeatherTheme::cardBg, WeatherTheme::cardBorder);
            this.cards.show(this.container, CARD_EMPTY);
            return;
        }

        final Color[] gradient = WeatherTheme.heroGradientForCondition(state.getConditionText());
        this.setGradientFill(gradient[0], gradient[1], new Color(255, 255, 255, 45));

        updateCityText(state.getCityText());
        this.weatherIconLabel.setIcon(WeatherIcon.forCondition(state.getConditionText(), 76, true));
        this.temperatureLabel.setText(state.getTemperatureText());
        this.conditionLabel.setText(state.getConditionText());
        this.feelsLikeValueLabel.setText(stripPrefix(state.getFeelsLikeText(), "Feels like "));
        this.humidityValueLabel.setText(stripPrefix(state.getHumidityText(), "Humidity "));
        this.windValueLabel.setText(stripPrefix(state.getWindText(), "Wind "));

        this.cards.show(this.container, CARD_WEATHER);
        this.revalidate();
        this.repaint();
    }

    private void updateCityText(String cityText) {
        final int separator = cityText.indexOf(" - ");
        if (separator > 0) {
            this.cityTitleLabel.setText(cityText.substring(0, separator));
            this.regionSubtitleLabel.setText(cityText.substring(separator + 3));
        }
        else {
            this.cityTitleLabel.setText(cityText);
            this.regionSubtitleLabel.setText(" ");
        }
    }

    private static String stripPrefix(String text, String prefix) {
        if (text != null && text.startsWith(prefix)) {
            return text.substring(prefix.length());
        }
        return text == null ? "" : text;
    }

    private static String escapeHtml(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
