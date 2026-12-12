package view;

import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * A modern rounded search bar containing an icon, a borderless text field with
 * placeholder text, and a clear button.
 */
class LabelTextPanel extends RoundedCardPanel {

    private static final String PLACEHOLDER = "Search a city (e.g. Toronto, Tokyo, London)...";

    private final JTextField textField;
    private final JButton clearButton = new JButton("\u00D7");
    private boolean focused;

    LabelTextPanel(JLabel leadingLabel, JTextField textField) {
        this.textField = textField;
        this.setArc(WeatherTheme.PILL_ARC);
        this.setLayout(new BorderLayout(10, 0));

        leadingLabel.setIcon(WeatherIcon.themed(WeatherIcon.Kind.SEARCH, 18, WeatherTheme::textMuted));
        leadingLabel.setText("");
        leadingLabel.setBorder(new EmptyBorder(0, 6, 0, 0));

        configureTextField();
        configureClearButton();

        final JPanel inner = new JPanel(new BorderLayout(10, 0));
        inner.setOpaque(false);
        inner.setBorder(new EmptyBorder(8, 10, 8, 10));
        inner.add(leadingLabel, BorderLayout.WEST);
        inner.add(this.textField, BorderLayout.CENTER);
        inner.add(this.clearButton, BorderLayout.EAST);

        this.add(inner, BorderLayout.CENTER);
        updateBorder(false);
    }

    private void configureTextField() {
        this.textField.setOpaque(false);
        this.textField.setBorder(new EmptyBorder(4, 0, 4, 0));
        this.textField.setFont(WeatherTheme.font(Font.PLAIN, 15));
        WeatherTheme.bindForeground(this.textField, WeatherTheme::textPrimary);
        WeatherTheme.bind(() -> this.textField.setCaretColor(WeatherTheme.accent()));

        this.textField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent event) {
                updateBorder(true);
            }

            @Override
            public void focusLost(FocusEvent event) {
                updateBorder(false);
            }
        });

        this.textField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                syncClearButton();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                syncClearButton();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                syncClearButton();
            }
        });
    }

    private void configureClearButton() {
        this.clearButton.setFont(WeatherTheme.font(Font.PLAIN, 18));
        WeatherTheme.bindForeground(this.clearButton, WeatherTheme::textMuted);
        this.clearButton.setBorder(new EmptyBorder(0, 0, 0, 0));
        this.clearButton.setMargin(new Insets(0, 0, 0, 0));
        this.clearButton.setContentAreaFilled(false);
        this.clearButton.setBorderPainted(false);
        this.clearButton.setFocusPainted(false);
        this.clearButton.setOpaque(false);
        this.clearButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        this.clearButton.setPreferredSize(new Dimension(26, 26));
        this.clearButton.setToolTipText("Clear search");
        this.clearButton.setVisible(false);
        this.clearButton.addActionListener(event -> {
            this.textField.setText("");
            this.textField.requestFocusInWindow();
        });
    }

    private void syncClearButton() {
        this.clearButton.setVisible(!this.textField.getText().isEmpty());
        this.repaint();
    }

    private void updateBorder(boolean focused) {
        this.focused = focused;
        this.setSolidFill(WeatherTheme::cardBg,
                () -> this.focused ? WeatherTheme.accent() : WeatherTheme.cardBorder());
    }

    @Override
    protected void paintChildren(Graphics graphics) {
        super.paintChildren(graphics);
        if (this.textField.getText().isEmpty()) {
            final Graphics2D g2 = (Graphics2D) graphics.create();
            try {
                WeatherTheme.applyQualityHints(g2);
                g2.setFont(this.textField.getFont());
                g2.setColor(WeatherTheme.textHint());
                final FontMetrics fm = g2.getFontMetrics();
                final int x = this.textField.getParent().getX() + this.textField.getX();
                final int y = this.textField.getParent().getY() + this.textField.getY()
                        + (this.textField.getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(PLACEHOLDER, x, y);
            }
            finally {
                g2.dispose();
            }
        }
    }
}
