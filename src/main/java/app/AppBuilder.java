package app;

import javax.swing.JFrame;
import javax.swing.WindowConstants;

import view.MainView;

/**
 * The composition root of the application.
 * <p>
 * Each use case contributes one {@code add...UseCase()} method that constructs its
 * controller, interactor, presenter, view model and data access object, and wires the
 * controller into the view. This class is therefore the only place in the program that
 * knows every concrete implementation, which is the role Clean Architecture gives to the
 * "main component".
 */
public class AppBuilder {

    private MainView mainView;

    /**
     * Adds the application window. Every other view is assembled inside it.
     * @return this builder
     */
    public AppBuilder addMainView() {
        this.mainView = new MainView();
        return this;
    }

    /**
     * Creates the application window and shows the dashboard.
     * @return the application frame
     */
    public JFrame build() {
        final JFrame application = new JFrame("Weather");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        application.setContentPane(this.mainView);
        return application;
    }
}
