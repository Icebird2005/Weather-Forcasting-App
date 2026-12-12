package view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.function.Supplier;

import javax.swing.BorderFactory;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

/**
 * The View for the look of the window. A button opens a drop-down menu with
 * System, Day/Night, Light and Dark. In the first two modes the window changes
 * by itself while it is open: when the operating system switches between dark
 * and light, or when the clock passes sunrise or sunset.
 */
public class ThemeTogglePanel extends JPanel {

    private static final int CHECK_MILLIS = 30_000;
    private static final int BUTTON_EXTRA_WIDTH = 4;
    private static final String ARROW = " \u25BE";
    private static final String PREFIX = "Theme: ";
    private static final int ROW_HEIGHT = 34;
    private static final int ROW_TEXT_X = 32;
    private static final int ROW_PADDING_RIGHT = 18;
    private static final int POPUP_GAP = 4;

    private final ThemeResolver resolver;
    private final Supplier<Optional<Boolean>> systemAppearance;
    private final RoundedButton button = new RoundedButton(PREFIX, RoundedButton.Variant.SECONDARY);
    private final JPopupMenu menu = new JPopupMenu();
    private ThemeMode mode = ThemeMode.SYSTEM;

    /**
     * Creates the drop-down, applies the look right away, and keeps it up to date.
     */
    public ThemeTogglePanel() {
        this(new ThemeResolver(), SystemAppearance::isDark);
    }

    ThemeTogglePanel(ThemeResolver resolver, Supplier<Optional<Boolean>> systemAppearance) {
        this.resolver = resolver;
        this.systemAppearance = systemAppearance;

        this.setOpaque(false);
        this.setLayout(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        this.add(this.button);

        buildMenu();
        this.button.addActionListener(event -> this.menu.show(this.button, 0,
                this.button.getHeight() + POPUP_GAP));
        reserveButtonWidth();

        refresh(true);

        final Timer timer = new Timer(CHECK_MILLIS, event -> refresh(false));
        timer.setRepeats(true);
        timer.start();
    }

    ThemeMode getMode() {
        return this.mode;
    }

    /**
     * Chooses a mode, as if it had been picked in the menu.
     * @param chosen the mode to use from now on
     */
    void selectMode(ThemeMode chosen) {
        this.mode = chosen;
        refresh(false);
    }

    private void buildMenu() {
        this.menu.setLayout(new GridLayout(0, 1));
        this.menu.setFocusable(false);
        WeatherTheme.bind(() -> {
            this.menu.setOpaque(true);
            this.menu.setBackground(WeatherTheme.cardBg());
            this.menu.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(WeatherTheme.cardBorder(), 1),
                    new EmptyBorder(POPUP_GAP, POPUP_GAP, POPUP_GAP, POPUP_GAP)));
        });
        for (ThemeMode each : ThemeMode.values()) {
            final ModeItem item = new ModeItem(each);
            item.addActionListener(event -> selectMode(each));
            this.menu.add(item);
        }
    }

    /**
     * Looks at the clock or the operating system again and updates the window.
     * @param immediately true to ask the system on the calling thread, which is
     *                    only fit for the moment before the window is shown
     */
    private void refresh(boolean immediately) {
        final ThemeMode current = this.mode;
        showMode(current);
        if (current == ThemeMode.SYSTEM && !immediately) {
            new SwingWorker<Optional<Boolean>, Void>() {
                @Override
                protected Optional<Boolean> doInBackground() {
                    return systemAppearance.get();
                }

                @Override
                protected void done() {
                    try {
                        if (mode == current) {
                            apply(resolver.isDark(current, get()));
                        }
                    }
                    catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                    }
                    catch (ExecutionException ex) {
                        apply(resolver.isDark(current, Optional.empty()));
                    }
                }
            }.execute();
        }
        else {
            final Optional<Boolean> system = current == ThemeMode.SYSTEM
                    ? this.systemAppearance.get() : Optional.empty();
            apply(this.resolver.isDark(current, system));
        }
    }

    private void apply(boolean dark) {
        WeatherTheme.applyPalette(dark);
        this.button.setToolTipText("Look: " + this.mode.getLabel() + " (now " + (dark ? "dark" : "light")
                + "). Click to choose.");
        this.menu.repaint();
    }

    private void showMode(ThemeMode shown) {
        this.button.setText(PREFIX + shown.getLabel() + ARROW);
    }

    private void reserveButtonWidth() {
        final FontMetrics metrics = this.button.getFontMetrics(this.button.getFont());
        int widest = 0;
        for (ThemeMode each : ThemeMode.values()) {
            widest = Math.max(widest, metrics.stringWidth(PREFIX + each.getLabel() + ARROW));
        }
        showMode(this.mode);
        final Dimension size = this.button.getPreferredSize();
        final int padding = size.width - metrics.stringWidth(this.button.getText());
        this.button.setPreferredSize(new Dimension(widest + padding + BUTTON_EXTRA_WIDTH, size.height));
    }

    /**
     * One row of the drop-down, painted in the theme colors. The row of the
     * mode in use carries a check mark.
     */
    private final class ModeItem extends JMenuItem {

        private final ThemeMode itemMode;

        ModeItem(ThemeMode itemMode) {
            super(itemMode.getLabel());
            this.itemMode = itemMode;
            this.setFont(WeatherTheme.font(Font.PLAIN, 13));
            this.setBorder(new EmptyBorder(0, ROW_TEXT_X, 0, ROW_PADDING_RIGHT));
            this.setOpaque(false);
            this.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        public Dimension getPreferredSize() {
            final FontMetrics metrics = this.getFontMetrics(this.getFont());
            final int width = ROW_TEXT_X + metrics.stringWidth(this.getText()) + ROW_PADDING_RIGHT;
            return new Dimension(Math.max(width, button.getWidth() - 2 * POPUP_GAP - 2), ROW_HEIGHT);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            final Graphics2D g2 = (Graphics2D) graphics.create();
            try {
                WeatherTheme.applyQualityHints(g2);
                final boolean chosen = this.itemMode == mode;

                if (this.getModel().isArmed() || this.getModel().isRollover()) {
                    g2.setColor(WeatherTheme.accentSoft());
                    g2.fillRoundRect(0, 0, this.getWidth(), this.getHeight(), 10, 10);
                }

                final Color text = chosen ? WeatherTheme.accent() : WeatherTheme.textPrimary();
                g2.setFont(chosen ? this.getFont().deriveFont(Font.BOLD) : this.getFont());
                final FontMetrics metrics = g2.getFontMetrics();
                g2.setColor(text);
                g2.drawString(this.getText(), ROW_TEXT_X,
                        (this.getHeight() - metrics.getHeight()) / 2 + metrics.getAscent());

                if (chosen) {
                    final int midY = this.getHeight() / 2;
                    g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawLine(11, midY, 15, midY + 4);
                    g2.drawLine(15, midY + 4, 22, midY - 4);
                }
            }
            finally {
                g2.dispose();
            }
        }
    }
}
