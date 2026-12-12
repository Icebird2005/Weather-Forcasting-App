package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.function.Supplier;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import interface_adapter.CityChosenListener;
import interface_adapter.search_city.SearchCityController;
import interface_adapter.search_city.SearchCityState;
import interface_adapter.search_city.SearchCityViewModel;
import use_case.CityData;

/**
 * The View for finding a city. The matches appear in a small list under the
 * text field while the user types.
 */
public class SearchPanel extends JPanel implements PropertyChangeListener {

    private static final int DELAY_MILLIS = 300;
    private static final int MIN_LENGTH = 2;
    private static final int ROW_HEIGHT = 44;
    private static final int MAX_ROWS = 7;

    private final JTextField cityInputField = new JTextField(24);
    private final LabelTextPanel searchBar = new LabelTextPanel(new JLabel("City"), this.cityInputField);
    private final JLabel statusLabel = new JLabel(" ");
    private final DefaultListModel<CityData> suggestions = new DefaultListModel<>();
    private final JList<CityData> suggestionList = new JList<>(this.suggestions);
    private final JPopupMenu popup = new JPopupMenu();
    private final Timer typingTimer;

    private SearchCityController controller;
    private CityChosenListener cityChosen;
    private Supplier<Color> statusColor = WeatherTheme::textMuted;
    private boolean choosing;

    /**
     * Creates the panel.
     * @param viewModel the view model to listen to
     */
    public SearchPanel(SearchCityViewModel viewModel) {
        viewModel.addPropertyChangeListener(this);

        this.typingTimer = new Timer(DELAY_MILLIS, event -> search());
        this.typingTimer.setRepeats(false);

        configurePopup();
        configureInputListeners();

        this.statusLabel.setFont(WeatherTheme.font(Font.PLAIN, 12));
        WeatherTheme.bind(() -> this.statusLabel.setForeground(this.statusColor.get()));
        this.statusLabel.setBorder(new EmptyBorder(4, 10, 0, 10));

        this.setLayout(new BorderLayout(0, 2));
        this.setOpaque(false);
        this.add(this.searchBar, BorderLayout.CENTER);
        this.add(this.statusLabel, BorderLayout.SOUTH);
    }

    private void configurePopup() {
        this.suggestionList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        this.suggestionList.setFocusable(false);
        this.suggestionList.setFixedCellHeight(ROW_HEIGHT);
        WeatherTheme.bindBackground(this.suggestionList, WeatherTheme::cardBg);
        this.suggestionList.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        this.suggestionList.setCellRenderer(new CityNameRenderer());

        this.popup.setFocusable(false);
        this.popup.setLayout(new BorderLayout());
        WeatherTheme.bind(() -> {
            this.popup.setBackground(WeatherTheme.cardBg());
            this.popup.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(WeatherTheme.cardBorder(), 1),
                    new EmptyBorder(4, 4, 4, 4)));
        });
        this.popup.add(this.suggestionList, BorderLayout.CENTER);
    }

    private void configureInputListeners() {
        this.cityInputField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                restartTimer();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                restartTimer();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                restartTimer();
            }
        });

        this.cityInputField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent event) {
                handleKey(event);
            }
        });

        this.suggestionList.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent event) {
                final int index = suggestionList.locationToIndex(event.getPoint());
                if (index >= 0 && index != suggestionList.getSelectedIndex()) {
                    suggestionList.setSelectedIndex(index);
                }
            }
        });

        this.suggestionList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                chooseSelected();
            }
        });
    }

    /**
     * Gives the panel the controller it should call.
     * @param controller the controller to call
     */
    public void setSearchCityController(SearchCityController controller) {
        this.controller = controller;
    }

    /**
     * Gives the panel something to tell when the user picks a city.
     * @param cityChosen the listener to tell
     */
    public void setCityChosenListener(CityChosenListener cityChosen) {
        this.cityChosen = cityChosen;
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {
        final SearchCityState state = (SearchCityState) event.getNewValue();
        SwingUtilities.invokeLater(() -> showState(state));
    }

    private void showStatusColor(Supplier<Color> color) {
        this.statusColor = color;
        this.statusLabel.setForeground(color.get());
    }

    private void restartTimer() {
        if (!this.choosing) {
            this.typingTimer.restart();
        }
    }

    private void search() {
        final String text = this.cityInputField.getText().trim();
        if (this.controller == null || text.length() < MIN_LENGTH) {
            this.popup.setVisible(false);
            if (text.isEmpty()) {
                this.statusLabel.setText(" ");
            }
            return;
        }

        final SearchCityController currentController = this.controller;
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                currentController.execute(text);
                return null;
            }
        }.execute();
    }

    private void showState(SearchCityState state) {
        this.suggestions.clear();
        for (CityData city : state.getSuggestions()) {
            this.suggestions.addElement(city);
        }

        if (!state.getErrorMessage().isEmpty()) {
            this.popup.setVisible(false);
            this.showStatusColor(WeatherTheme::errorText);
            this.statusLabel.setText(state.getErrorMessage());
        }
        else if (state.getSuggestions().isEmpty()) {
            this.popup.setVisible(false);
            this.showStatusColor(WeatherTheme::textMuted);
            if (state.getQuery().length() >= MIN_LENGTH) {
                this.statusLabel.setText("No city matches \"" + state.getQuery() + "\"");
            }
            else {
                this.statusLabel.setText(" ");
            }
        }
        else {
            this.showStatusColor(WeatherTheme::textMuted);
            this.statusLabel.setText(" ");
            showPopup();
        }
    }

    private void showPopup() {
        this.suggestionList.setSelectedIndex(0);
        final int rows = Math.min(this.suggestions.getSize(), MAX_ROWS);
        final int popupWidth = Math.max(this.searchBar.getWidth() - 8, 280);
        this.suggestionList.setFixedCellWidth(popupWidth - 10);
        this.popup.setPopupSize(new Dimension(popupWidth, rows * ROW_HEIGHT + 10));
        this.popup.show(this.searchBar, 4, this.searchBar.getHeight() - 2);
        this.cityInputField.requestFocusInWindow();
    }

    private void handleKey(KeyEvent event) {
        if (event.getKeyCode() == KeyEvent.VK_DOWN) {
            moveSelection(1);
            event.consume();
        }
        else if (event.getKeyCode() == KeyEvent.VK_UP) {
            moveSelection(-1);
            event.consume();
        }
        else if (event.getKeyCode() == KeyEvent.VK_ENTER && this.popup.isVisible()) {
            chooseSelected();
            event.consume();
        }
        else if (event.getKeyCode() == KeyEvent.VK_ESCAPE) {
            this.popup.setVisible(false);
        }
    }

    private void moveSelection(int step) {
        if (this.popup.isVisible()) {
            final int last = this.suggestions.getSize() - 1;
            final int next = Math.max(0, Math.min(last, this.suggestionList.getSelectedIndex() + step));
            this.suggestionList.setSelectedIndex(next);
            this.suggestionList.ensureIndexIsVisible(next);
        }
    }

    private void chooseSelected() {
        final CityData chosen = this.suggestionList.getSelectedValue();
        if (chosen != null) {
            this.choosing = true;
            this.cityInputField.setText(chosen.displayName());
            this.choosing = false;
            this.popup.setVisible(false);
            this.showStatusColor(WeatherTheme::textMuted);
            this.statusLabel.setText("Showing weather for " + chosen.displayName());
            if (this.cityChosen != null) {
                this.cityChosen.cityChosen(chosen);
            }
        }
    }

    /**
     * Draws each matching city with a location pin, bold city name, and muted region.
     */
    private static final class CityNameRenderer extends JPanel implements ListCellRenderer<CityData> {

        private final JLabel iconLabel = new JLabel();
        private final JLabel primaryLabel = new JLabel();
        private final JLabel secondaryLabel = new JLabel();

        private CityNameRenderer() {
            this.setLayout(new BorderLayout(10, 0));
            this.setBorder(new EmptyBorder(6, 12, 6, 12));

            this.primaryLabel.setFont(WeatherTheme.font(Font.BOLD, 13));
            this.secondaryLabel.setFont(WeatherTheme.font(Font.PLAIN, 12));

            final JPanel textStack = new JPanel(new BorderLayout(0, 1));
            textStack.setOpaque(false);
            textStack.add(this.primaryLabel, BorderLayout.NORTH);
            textStack.add(this.secondaryLabel, BorderLayout.SOUTH);

            this.add(this.iconLabel, BorderLayout.WEST);
            this.add(textStack, BorderLayout.CENTER);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends CityData> list, CityData city,
                                                      int index, boolean selected, boolean focused) {
            if (city != null) {
                this.primaryLabel.setText(city.getName());
                this.secondaryLabel.setText(formatLocation(city));
            }
            else {
                this.primaryLabel.setText("");
                this.secondaryLabel.setText("");
            }

            if (selected) {
                this.setBackground(WeatherTheme.accentSoft());
                this.primaryLabel.setForeground(WeatherTheme.accentHover());
                this.secondaryLabel.setForeground(WeatherTheme.accent());
                this.iconLabel.setIcon(WeatherIcon.themed(WeatherIcon.Kind.PIN, 16, WeatherTheme::accent));
            }
            else {
                this.setBackground(WeatherTheme.cardBg());
                this.primaryLabel.setForeground(WeatherTheme.textPrimary());
                this.secondaryLabel.setForeground(WeatherTheme.textMuted());
                this.iconLabel.setIcon(WeatherIcon.themed(WeatherIcon.Kind.PIN, 16, WeatherTheme::textHint));
            }
            this.setOpaque(true);
            return this;
        }

        private static String formatLocation(CityData city) {
            final StringBuilder sb = new StringBuilder();
            if (!city.getRegion().isEmpty()) {
                sb.append(city.getRegion());
            }
            if (!city.getCountry().isEmpty()) {
                if (sb.length() > 0) {
                    sb.append(", ");
                }
                sb.append(city.getCountry());
            }
            return sb.length() == 0 ? city.displayName() : sb.toString();
        }
    }
}
