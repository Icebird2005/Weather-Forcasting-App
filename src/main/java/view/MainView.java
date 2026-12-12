package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;

import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * The View for the main window. It has a title and four areas.
 * Each use case puts its own panel into one area.
 */
public class MainView extends JPanel {

    /**
     * The four areas of the window. Each area belongs to one use case.
     */
    public enum Area {
        SEARCH,
        CURRENT,
        TOMORROW,
        DEFAULT_CITY
    }

    private static final int GAP = 16;
    private static final int OUTER_PADDING_H = 22;
    private static final int OUTER_PADDING_V = 18;
    private static final int WINDOW_WIDTH = 980;
    private static final int WINDOW_HEIGHT = 680;
    private static final int MIN_WIDTH = 820;
    private static final int MIN_HEIGHT = 580;

    private final JPanel searchArea = createArea("Search a city");
    private final JPanel currentArea = createArea("Current weather");
    private final JPanel tomorrowArea = createArea("Tomorrow");
    private final JPanel defaultCityArea = createArea("Default city");
    private final JPanel actions = createActions();
    private final JPanel header = createHeader();

    /**
     * Creates the main window with four empty areas.
     */
    public MainView() {
        this.setLayout(new BorderLayout(0, GAP));
        this.setOpaque(true);
        this.setBorder(new EmptyBorder(OUTER_PADDING_V, OUTER_PADDING_H, OUTER_PADDING_V, OUTER_PADDING_H));
        this.setPreferredSize(new Dimension(WINDOW_WIDTH, WINDOW_HEIGHT));
        this.setMinimumSize(new Dimension(MIN_WIDTH, MIN_HEIGHT));

        WeatherTheme.bind(this::repaint);

        this.header.add(this.actions, BorderLayout.EAST);
        this.add(this.header, BorderLayout.NORTH);
        this.add(createBody(), BorderLayout.CENTER);
        this.add(this.defaultCityArea, BorderLayout.SOUTH);
    }

    /**
     * Puts a panel into one of the four areas.
     * @param area the area to fill
     * @param panel the panel to show in that area
     */
    public void setArea(Area area, JComponent panel) {
        final JPanel target = getAreaPanel(area);
        target.removeAll();
        target.add(panel, BorderLayout.CENTER);
        target.revalidate();
        target.repaint();
    }

    /**
     * Puts the unit switch at the right end of the title bar.
     * @param toggle the switch to show
     */
    public void setUnitToggle(JComponent toggle) {
        this.actions.add(toggle);
        this.actions.revalidate();
        this.actions.repaint();
    }

    /**
     * Puts the theme switch at the right end of the title bar, before the unit switch.
     * @param toggle the switch to show
     */
    public void setThemeToggle(JComponent toggle) {
        this.actions.add(toggle, 0);
        this.actions.revalidate();
        this.actions.repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        final Graphics2D g2 = (Graphics2D) graphics.create();
        try {
            WeatherTheme.applyQualityHints(g2);
            g2.setPaint(new GradientPaint(
                    0f, 0f, WeatherTheme.windowBgTop(),
                    0f, this.getHeight(), WeatherTheme.windowBgBottom()));
            g2.fillRect(0, 0, this.getWidth(), this.getHeight());
        }
        finally {
            g2.dispose();
        }
    }

    private JPanel getAreaPanel(Area area) {
        final JPanel target;
        if (area == Area.SEARCH) {
            target = this.searchArea;
        }
        else if (area == Area.CURRENT) {
            target = this.currentArea;
        }
        else if (area == Area.TOMORROW) {
            target = this.tomorrowArea;
        }
        else {
            target = this.defaultCityArea;
        }
        return target;
    }

    private static JPanel createActions() {
        final JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(6, 0, 6, 0));
        return panel;
    }

    private static JPanel createHeader() {
        final RoundedCardPanel iconBadge = new RoundedCardPanel();
        iconBadge.setShowShadow(false);
        iconBadge.setArc(14);
        iconBadge.setGradientFill(new Color(0x2563EB), new Color(0x60A5FA), null);
        iconBadge.setLayout(new BorderLayout());
        iconBadge.setPreferredSize(new Dimension(42, 42));
        final JLabel badgeIcon = new JLabel(WeatherIcon.forCondition("Partly cloudy", 26, true),
                SwingConstants.CENTER);
        iconBadge.add(badgeIcon, BorderLayout.CENTER);

        final JLabel title = new JLabel("Weather");
        title.setFont(WeatherTheme.font(Font.BOLD, 24));
        WeatherTheme.bindForeground(title, WeatherTheme::textPrimary);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        final JLabel subtitle = new JLabel("Live conditions and tomorrow's forecast at a glance");
        subtitle.setFont(WeatherTheme.font(Font.PLAIN, 13));
        WeatherTheme.bindForeground(subtitle, WeatherTheme::textMuted);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        final JPanel titleStack = new JPanel();
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));
        titleStack.setOpaque(false);
        titleStack.add(title);
        titleStack.add(subtitle);

        final JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 2, 2, 2));
        header.add(iconBadge, BorderLayout.WEST);
        header.add(titleStack, BorderLayout.CENTER);
        return header;
    }

    private JPanel createBody() {
        final JPanel cards = new JPanel(new GridLayout(1, 2, GAP, GAP));
        cards.setOpaque(false);
        cards.add(this.currentArea);
        cards.add(this.tomorrowArea);

        final JPanel body = new JPanel(new BorderLayout(0, GAP));
        body.setOpaque(false);
        body.add(this.searchArea, BorderLayout.NORTH);
        body.add(cards, BorderLayout.CENTER);
        return body;
    }

    private static JPanel createArea(String hint) {
        final RoundedCardPanel placeholderCard = new RoundedCardPanel();
        placeholderCard.setLayout(new BorderLayout());

        final JLabel placeholder = new JLabel(hint, SwingConstants.CENTER);
        placeholder.setFont(WeatherTheme.font(Font.PLAIN, 13));
        WeatherTheme.bindForeground(placeholder, WeatherTheme::textMuted);
        placeholder.setBorder(new EmptyBorder(24, 24, 24, 24));
        placeholderCard.add(placeholder, BorderLayout.CENTER);

        final JPanel area = new JPanel(new BorderLayout());
        area.setOpaque(false);
        area.add(placeholderCard, BorderLayout.CENTER);
        return area;
    }
}
