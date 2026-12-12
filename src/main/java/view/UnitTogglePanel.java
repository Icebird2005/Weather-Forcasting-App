package view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.ButtonGroup;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import interface_adapter.SpeedUnit;
import interface_adapter.TemperatureUnit;
import interface_adapter.UnitSettings;
import interface_adapter.UnitViewModel;

/**
 * The View for the unit switches: two small pills side by side, one for the
 * temperature unit and one for the speed unit. Each one is chosen on its own,
 * and the chosen part is highlighted.
 */
public class UnitTogglePanel extends JPanel implements PropertyChangeListener {

    private static final int ARC = 14;
    private static final int GAP = 3;
    private static final int PILL_GAP = 8;

    private final UnitViewModel viewModel;
    private final SegmentButton celsiusButton = new SegmentButton("\u00B0C", "Show temperatures in Celsius");
    private final SegmentButton fahrenheitButton = new SegmentButton("\u00B0F", "Show temperatures in Fahrenheit");
    private final SegmentButton kmhButton = new SegmentButton("km/h", "Show speeds in kilometres per hour");
    private final SegmentButton mphButton = new SegmentButton("mph", "Show speeds in miles per hour");

    /**
     * Creates the switches.
     * @param viewModel the view model that holds the chosen units
     */
    public UnitTogglePanel(UnitViewModel viewModel) {
        this.viewModel = viewModel;
        viewModel.addPropertyChangeListener(this);

        this.setOpaque(false);
        this.setLayout(new FlowLayout(FlowLayout.RIGHT, PILL_GAP, 0));

        this.add(createPill(this.celsiusButton, this.fahrenheitButton));
        this.add(createPill(this.kmhButton, this.mphButton));

        this.celsiusButton.addActionListener(event -> viewModel.selectTemperature(TemperatureUnit.CELSIUS));
        this.fahrenheitButton.addActionListener(event -> viewModel.selectTemperature(TemperatureUnit.FAHRENHEIT));
        this.kmhButton.addActionListener(event -> viewModel.selectSpeed(SpeedUnit.KILOMETRES_PER_HOUR));
        this.mphButton.addActionListener(event -> viewModel.selectSpeed(SpeedUnit.MILES_PER_HOUR));

        showSelection(viewModel.getState());
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {
        final UnitSettings settings = this.viewModel.getState();
        SwingUtilities.invokeLater(() -> showSelection(settings));
    }

    private void showSelection(UnitSettings settings) {
        this.celsiusButton.setSelected(settings.getTemperature() == TemperatureUnit.CELSIUS);
        this.fahrenheitButton.setSelected(settings.getTemperature() == TemperatureUnit.FAHRENHEIT);
        this.kmhButton.setSelected(settings.getSpeed() == SpeedUnit.KILOMETRES_PER_HOUR);
        this.mphButton.setSelected(settings.getSpeed() == SpeedUnit.MILES_PER_HOUR);
    }

    private static JPanel createPill(SegmentButton first, SegmentButton second) {
        final ButtonGroup group = new ButtonGroup();
        group.add(first);
        group.add(second);

        final JPanel pill = new JPanel(new FlowLayout(FlowLayout.CENTER, GAP, GAP)) {
            @Override
            protected void paintComponent(Graphics graphics) {
                final Graphics2D g2 = (Graphics2D) graphics.create();
                try {
                    WeatherTheme.applyQualityHints(g2);
                    final RoundRectangle2D outline = new RoundRectangle2D.Double(
                            0.5, 0.5, getWidth() - 1.0, getHeight() - 1.0, ARC + 4, ARC + 4);
                    g2.setColor(WeatherTheme.cardBg());
                    g2.fill(outline);
                    g2.setColor(WeatherTheme.buttonSecondaryBorder());
                    g2.setStroke(new BasicStroke(1f));
                    g2.draw(outline);
                }
                finally {
                    g2.dispose();
                }
                super.paintComponent(graphics);
            }
        };
        pill.setOpaque(false);
        pill.add(first);
        pill.add(second);
        return pill;
    }

    /**
     * One part of a pill, painted in the same style as the other buttons.
     */
    private static final class SegmentButton extends JToggleButton {

        private boolean hovered;

        SegmentButton(String text, String tooltip) {
            super(text);
            this.setToolTipText(tooltip);
            this.setFont(WeatherTheme.font(Font.BOLD, 12));
            this.setBorder(new EmptyBorder(6, 12, 6, 12));
            this.setContentAreaFilled(false);
            this.setBorderPainted(false);
            this.setFocusPainted(false);
            this.setOpaque(false);
            this.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            this.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent event) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent event) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            final Graphics2D g2 = (Graphics2D) graphics.create();
            try {
                WeatherTheme.applyQualityHints(g2);
                final int width = this.getWidth();
                final int height = this.getHeight();

                if (this.isSelected()) {
                    g2.setColor(this.hovered ? WeatherTheme.accentHover() : WeatherTheme.accent());
                    g2.fill(new RoundRectangle2D.Double(0, 0, width, height, ARC, ARC));
                }
                else if (this.hovered) {
                    g2.setColor(WeatherTheme.buttonSecondaryHover());
                    g2.fill(new RoundRectangle2D.Double(0, 0, width, height, ARC, ARC));
                }

                g2.setFont(this.getFont());
                final FontMetrics fm = g2.getFontMetrics();
                final String text = this.getText();
                g2.setColor(this.isSelected() ? Color.WHITE : WeatherTheme.textSecondary());
                g2.drawString(text, (width - fm.stringWidth(text)) / 2,
                        (height - fm.getHeight()) / 2 + fm.getAscent());
            }
            finally {
                g2.dispose();
            }
        }
    }
}
