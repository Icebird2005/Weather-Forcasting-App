package view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;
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
    private static final int ROW_HEIGHT = 22;
    private static final int MAX_ROWS = 8;

    private final JTextField cityInputField = new JTextField(24);
    private final JLabel statusLabel = new JLabel(" ");
    private final DefaultListModel<CityData> suggestions = new DefaultListModel<>();
    private final JList<CityData> suggestionList = new JList<>(this.suggestions);
    private final JPopupMenu popup = new JPopupMenu();
    private final Timer typingTimer;

    private SearchCityController controller;
    private CityChosenListener cityChosen;
    private boolean choosing;

    /**
     * Creates the panel.
     * @param viewModel the view model to listen to
     */
    public SearchPanel(SearchCityViewModel viewModel) {
        viewModel.addPropertyChangeListener(this);

        this.typingTimer = new Timer(DELAY_MILLIS, event -> search());
        this.typingTimer.setRepeats(false);

        this.suggestionList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        this.suggestionList.setFocusable(false);
        this.suggestionList.setCellRenderer(new CityNameRenderer());
        this.popup.setFocusable(false);
        this.popup.add(this.suggestionList);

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

        this.suggestionList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                chooseSelected();
            }
        });

        this.setLayout(new BorderLayout(0, 4));
        this.setOpaque(false);
        this.add(new LabelTextPanel(new JLabel("City"), this.cityInputField), BorderLayout.CENTER);
        this.add(this.statusLabel, BorderLayout.SOUTH);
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

    private void restartTimer() {
        if (!this.choosing) {
            this.typingTimer.restart();
        }
    }

    private void search() {
        final String text = this.cityInputField.getText().trim();
        if (this.controller == null || text.length() < MIN_LENGTH) {
            this.popup.setVisible(false);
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
            this.statusLabel.setText(state.getErrorMessage());
        }
        else if (state.getSuggestions().isEmpty()) {
            this.popup.setVisible(false);
            if (state.getQuery().length() >= MIN_LENGTH) {
                this.statusLabel.setText("No city matches \"" + state.getQuery() + "\"");
            }
            else {
                this.statusLabel.setText(" ");
            }
        }
        else {
            this.statusLabel.setText(" ");
            showPopup();
        }
    }

    private void showPopup() {
        this.suggestionList.setSelectedIndex(0);
        final int rows = Math.min(this.suggestions.getSize(), MAX_ROWS);
        this.popup.setPopupSize(new Dimension(this.cityInputField.getWidth(), rows * ROW_HEIGHT));
        this.popup.show(this.cityInputField, 0, this.cityInputField.getHeight());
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
            this.statusLabel.setText("Selected " + chosen.displayName());
            if (this.cityChosen != null) {
                this.cityChosen.cityChosen(chosen);
            }
        }
    }

    /**
     * Draws a city as "Toronto - Ontario, Canada".
     */
    private static final class CityNameRenderer extends DefaultListCellRenderer {

        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean selected, boolean focused) {
            final String text;
            if (value instanceof CityData) {
                text = ((CityData) value).displayName();
            }
            else {
                text = "";
            }
            return super.getListCellRendererComponent(list, text, index, selected, focused);
        }
    }
}
