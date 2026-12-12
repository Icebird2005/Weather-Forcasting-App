package view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.geom.RoundRectangle2D;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Locale;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import interface_adapter.tomorrow_forecast.TomorrowForecastState;
import interface_adapter.tomorrow_forecast.TomorrowForecastViewModel;

/**
 * The View for the weather tomorrow, rendered as a clean forecast card.
 */
public class TomorrowPanel extends RoundedCardPanel implements PropertyChangeListener {

    private static final String CARD_EMPTY = "EMPTY";
    private static final String CARD_ERROR = "ERROR";
    private static final String CARD_FORECAST = "FORECAST";

    private static final int CARD_PADDING = 24;

    private final CardLayout cards = new CardLayout();
    private final JPanel container = new JPanel(this.cards);

    private final JLabel dayLabel = new JLabel(" ");
    private final JLabel weatherIconLabel = new JLabel();
    private final JLabel temperatureLabel = new JLabel(" ");
    private final JLabel conditionLabel = new JLabel(" ");
    private final JLabel precipitationValueLabel = new JLabel(" ");
    private final JLabel windValueLabel = new JLabel(" ");
    private final RoundedCardPanel adviceBanner = new RoundedCardPanel();
    private final JLabel adviceIconLabel = new JLabel();
    private final JLabel adviceLabel = new JLabel(" ");
    private final JLabel errorLabel = new JLabel(" ");
    private String advice;

    /**
     * Creates the panel.
     * @param viewModel the view model to listen to
     */
    public TomorrowPanel(TomorrowForecastViewModel viewModel) {
        viewModel.addPropertyChangeListener(this);

        this.setLayout(new BorderLayout());
        this.setSolidFill(WeatherTheme::cardBg, WeatherTheme::cardBorder);

        this.container.setOpaque(false);
        this.container.add(createEmptyCard(), CARD_EMPTY);
        this.container.add(createErrorCard(), CARD_ERROR);
        this.container.add(createForecastCard(), CARD_FORECAST);
        this.add(this.container, BorderLayout.CENTER);

        this.cards.show(this.container, CARD_EMPTY);

        WeatherTheme.bind(() -> {
            if (this.advice != null) {
                styleAdviceBanner(this.advice);
            }
        });
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {
        final TomorrowForecastState state = (TomorrowForecastState) event.getNewValue();
        SwingUtilities.invokeLater(() -> showState(state));
    }

    private JPanel createEmptyCard() {
        final JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(CARD_PADDING, CARD_PADDING, CARD_PADDING, CARD_PADDING));

        final JLabel icon = new JLabel(WeatherIcon.themed(WeatherIcon.Kind.PARTLY_CLOUDY, 64, WeatherTheme::accent));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        final JLabel title = new JLabel("Tomorrow's forecast");
        title.setFont(WeatherTheme.font(Font.BOLD, 17));
        WeatherTheme.bindForeground(title, WeatherTheme::textPrimary);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        final JLabel subtitle = new JLabel(
                "<html><div style='text-align:center;'>High &amp; low temperatures, rain chance,<br>"
                        + "and daily outlook will appear here.</div></html>",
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

        final JLabel title = new JLabel("Unable to load forecast");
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

    private JPanel createForecastCard() {
        final JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(CARD_PADDING, CARD_PADDING, CARD_PADDING, CARD_PADDING));

        panel.add(createHeaderSection(), BorderLayout.NORTH);
        panel.add(createHeroSection(), BorderLayout.CENTER);
        panel.add(createBottomSection(), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createHeaderSection() {
        final JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        final JPanel badgeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        badgeRow.setOpaque(false);
        badgeRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        badgeRow.add(createAccentBadge("TOMORROW'S OUTLOOK"));

        this.dayLabel.setFont(WeatherTheme.font(Font.BOLD, 20));
        WeatherTheme.bindForeground(this.dayLabel, WeatherTheme::textPrimary);
        this.dayLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        final JLabel hintLabel = new JLabel("High / low range & travel advice");
        hintLabel.setFont(WeatherTheme.font(Font.PLAIN, 13));
        WeatherTheme.bindForeground(hintLabel, WeatherTheme::textMuted);
        hintLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(badgeRow);
        header.add(Box.createVerticalStrut(12));
        header.add(this.dayLabel);
        header.add(Box.createVerticalStrut(2));
        header.add(hintLabel);
        return header;
    }

    private JPanel createHeroSection() {
        final JPanel hero = new JPanel(new BorderLayout(16, 0));
        hero.setOpaque(false);

        this.weatherIconLabel.setVerticalAlignment(SwingConstants.CENTER);

        final JPanel tempStack = new JPanel();
        tempStack.setOpaque(false);
        tempStack.setLayout(new BoxLayout(tempStack, BoxLayout.Y_AXIS));

        this.temperatureLabel.setFont(WeatherTheme.font(Font.BOLD, 38));
        WeatherTheme.bindForeground(this.temperatureLabel, WeatherTheme::textPrimary);
        this.temperatureLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        this.conditionLabel.setFont(WeatherTheme.font(Font.PLAIN, 16));
        WeatherTheme.bindForeground(this.conditionLabel, WeatherTheme::textSecondary);
        this.conditionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        tempStack.add(Box.createVerticalGlue());
        tempStack.add(this.temperatureLabel);
        tempStack.add(Box.createVerticalStrut(4));
        tempStack.add(this.conditionLabel);
        tempStack.add(Box.createVerticalGlue());

        hero.add(this.weatherIconLabel, BorderLayout.WEST);
        hero.add(tempStack, BorderLayout.CENTER);
        return hero;
    }

    private JPanel createBottomSection() {
        final JPanel bottom = new JPanel(new BorderLayout(0, 12));
        bottom.setOpaque(false);

        final JPanel metricsRow = new JPanel(new GridLayout(1, 2, 10, 0));
        metricsRow.setOpaque(false);
        metricsRow.add(createMetricTile(WeatherIcon.Kind.UMBRELLA, "PRECIPITATION", this.precipitationValueLabel));
        metricsRow.add(createMetricTile(WeatherIcon.Kind.WIND, "MAX WIND", this.windValueLabel));

        this.adviceBanner.setShowShadow(false);
        this.adviceBanner.setArc(WeatherTheme.TILE_ARC);
        this.adviceBanner.setLayout(new BorderLayout(10, 0));
        this.adviceBanner.setBorder(new EmptyBorder(11, 14, 11, 14));

        this.adviceIconLabel.setVerticalAlignment(SwingConstants.CENTER);
        this.adviceLabel.setFont(WeatherTheme.font(Font.BOLD, 13));

        this.adviceBanner.add(this.adviceIconLabel, BorderLayout.WEST);
        this.adviceBanner.add(this.adviceLabel, BorderLayout.CENTER);

        bottom.add(metricsRow, BorderLayout.NORTH);
        bottom.add(this.adviceBanner, BorderLayout.SOUTH);
        return bottom;
    }

    private static JPanel createMetricTile(WeatherIcon.Kind iconKind, String title, JLabel valueLabel) {
        final RoundedCardPanel tile = new RoundedCardPanel();
        tile.setShowShadow(false);
        tile.setArc(WeatherTheme.TILE_ARC);
        tile.setSolidFill(WeatherTheme::tileBg, WeatherTheme::tileBorder);
        tile.setLayout(new BoxLayout(tile, BoxLayout.Y_AXIS));
        tile.setBorder(new EmptyBorder(10, 12, 10, 12));

        final JLabel titleLabel = new JLabel(title,
                WeatherIcon.themed(iconKind, 14, WeatherTheme::textMuted),
                SwingConstants.LEFT);
        titleLabel.setIconTextGap(6);
        titleLabel.setFont(WeatherTheme.font(Font.BOLD, 10));
        WeatherTheme.bindForeground(titleLabel, WeatherTheme::textMuted);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        valueLabel.setFont(WeatherTheme.font(Font.BOLD, 15));
        WeatherTheme.bindForeground(valueLabel, WeatherTheme::textPrimary);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        tile.add(titleLabel);
        tile.add(Box.createVerticalStrut(6));
        tile.add(valueLabel);
        return tile;
    }

    private static JLabel createAccentBadge(String text) {
        final JLabel badge = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics graphics) {
                final Graphics2D g2 = (Graphics2D) graphics.create();
                try {
                    WeatherTheme.applyQualityHints(g2);
                    g2.setColor(WeatherTheme.accentSoft());
                    g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 12, 12));
                }
                finally {
                    g2.dispose();
                }
                super.paintComponent(graphics);
            }
        };
        badge.setFont(WeatherTheme.font(Font.BOLD, 10));
        WeatherTheme.bindForeground(badge, WeatherTheme::accent);
        badge.setBorder(new EmptyBorder(4, 10, 4, 10));
        badge.setOpaque(false);
        return badge;
    }

    private void showState(TomorrowForecastState state) {
        if (!state.getErrorMessage().isEmpty()) {
            this.setSolidFill(WeatherTheme::errorBg, WeatherTheme::errorBorder);
            this.errorLabel.setText("<html><div style='text-align:center;'>"
                    + escapeHtml(state.getErrorMessage()) + "</div></html>");
            this.cards.show(this.container, CARD_ERROR);
            return;
        }

        if (state.getDayText().isEmpty()) {
            this.setSolidFill(WeatherTheme::cardBg, WeatherTheme::cardBorder);
            this.cards.show(this.container, CARD_EMPTY);
            return;
        }

        this.setSolidFill(WeatherTheme::cardBg, WeatherTheme::cardBorder);
        this.dayLabel.setText(stripPrefix(state.getDayText(), "Tomorrow - "));
        this.weatherIconLabel.setIcon(WeatherIcon.forCondition(state.getConditionText(), 68, false));
        this.temperatureLabel.setText(state.getTemperatureText());
        this.conditionLabel.setText(state.getConditionText());
        this.precipitationValueLabel.setText(stripPrefix(state.getPrecipitationText(), "Rain or snow "));
        this.windValueLabel.setText(stripPrefix(state.getWindText(), "Wind up to "));
        styleAdviceBanner(state.getAdviceText());

        this.cards.show(this.container, CARD_FORECAST);
        this.revalidate();
        this.repaint();
    }

    private void styleAdviceBanner(String advice) {
        this.advice = advice;
        final String lower = advice == null ? "" : advice.toLowerCase(Locale.ENGLISH);
        if (lower.contains("umbrella") || lower.contains("freezing") || lower.contains("ice")) {
            this.adviceBanner.setSolidFill(WeatherTheme::accentSoft, WeatherTheme::accentSoftBorder);
            this.adviceIconLabel.setIcon(WeatherIcon.themed(WeatherIcon.Kind.UMBRELLA, 18, WeatherTheme::accent));
            this.adviceLabel.setForeground(WeatherTheme.accentHover());
        }
        else if (lower.contains("hot") || lower.contains("windy")) {
            this.adviceBanner.setSolidFill(WeatherTheme::warningBg, WeatherTheme::warningBorder);
            this.adviceIconLabel.setIcon(WeatherIcon.themed(WeatherIcon.Kind.ALERT, 18, WeatherTheme::warningText));
            this.adviceLabel.setForeground(WeatherTheme.warningText());
        }
        else {
            this.adviceBanner.setSolidFill(WeatherTheme::goodBg, WeatherTheme::goodBorder);
            this.adviceIconLabel.setIcon(WeatherIcon.themed(WeatherIcon.Kind.SPARKLE, 18, WeatherTheme::goodText));
            this.adviceLabel.setForeground(WeatherTheme.goodText());
        }
        this.adviceLabel.setText("<html>" + escapeHtml(advice == null ? "" : advice) + "</html>");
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
