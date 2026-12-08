package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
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
    private static final int WINDOW_WIDTH = 980;
    private static final int WINDOW_HEIGHT = 680;
    private static final Color BACKGROUND = new Color(0xF4F6F9);
    private static final Color MUTED = new Color(0x8A94A6);
    private static final Font TITLE_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 22);
    private static final Font TEXT_FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 13);

    private final JPanel searchArea = createArea("Search a city");
    private final JPanel currentArea = createArea("Current weather");
    private final JPanel tomorrowArea = createArea("Tomorrow");
    private final JPanel defaultCityArea = createArea("Default city");

    /**
     * Creates the main window with four empty areas.
     */
    public MainView() {
        this.setLayout(new BorderLayout());
        this.setBackground(BACKGROUND);
        this.setBorder(new EmptyBorder(GAP, GAP, GAP, GAP));
        this.setPreferredSize(new Dimension(WINDOW_WIDTH, WINDOW_HEIGHT));

        this.add(createHeader(), BorderLayout.NORTH);
        this.add(createBody(), BorderLayout.CENTER);
        this.add(defaultCityArea, BorderLayout.SOUTH);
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

    private JPanel getAreaPanel(Area area) {
        final JPanel target;
        if (area == Area.SEARCH) {
            target = searchArea;
        }
        else if (area == Area.CURRENT) {
            target = currentArea;
        }
        else if (area == Area.TOMORROW) {
            target = tomorrowArea;
        }
        else {
            target = defaultCityArea;
        }
        return target;
    }

    private static JPanel createHeader() {
        final JLabel title = new JLabel("Weather");
        title.setFont(TITLE_FONT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        final JLabel subtitle = new JLabel("Type a city to see the weather now and tomorrow.");
        subtitle.setFont(TEXT_FONT);
        subtitle.setForeground(MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        final JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, GAP, 0));
        header.add(title);
        header.add(subtitle);
        return header;
    }

    private JPanel createBody() {
        final JPanel cards = new JPanel(new GridLayout(1, 2, GAP, GAP));
        cards.setOpaque(false);
        cards.add(currentArea);
        cards.add(tomorrowArea);

        final JPanel body = new JPanel(new BorderLayout(0, GAP));
        body.setOpaque(false);
        body.add(searchArea, BorderLayout.NORTH);
        body.add(cards, BorderLayout.CENTER);
        return body;
    }

    private static JPanel createArea(String hint) {
        final JLabel placeholder = new JLabel(hint, SwingConstants.CENTER);
        placeholder.setForeground(MUTED);
        placeholder.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createDashedBorder(MUTED),
                new EmptyBorder(24, 24, 24, 24)));

        final JPanel area = new JPanel(new BorderLayout());
        area.setOpaque(false);
        area.add(placeholder, BorderLayout.CENTER);
        return area;
    }
}
