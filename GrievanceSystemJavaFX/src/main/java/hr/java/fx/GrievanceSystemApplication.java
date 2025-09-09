package hr.java.fx;

import hr.java.fx.controller.IntroductionController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

/**
 * Main class for the Grievance System Application.
 * This class serves as the entry point of the JavaFX application
 * and is responsible for initializing and displaying the primary stage (window).
 *
 * <p>The application uses JavaFX framework for UI components and requires an
 * FXML file {@code hello-view.fxml} along with a CSS file {@code styles.css}.</p>
 *
 */
public class GrievanceSystemApplication extends Application {

    /**
     * Called at the start of the application.
     * Initializes the primary stage, sets up the Scene using an FXML file, and applies the CSS styles.
     *
     * @param  stage       the primary stage for this application, provided by JavaFX runtime
     * @throws IOException if the FXML file or CSS resource cannot be loaded
     */
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(GrievanceSystemApplication.class.getResource("hello-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 900, 600);

        IntroductionController controller = fxmlLoader.getController();
        controller.initialize(stage);

        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("styles.css")).toExternalForm());
        stage.setTitle("Grievance System Application");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * The main method and entry point of the Java application.
     * This method launches the JavaFX application by passing to the launch() method.
     *
     * <p>This method does not perform additional initialization tasks, as
     * all necessary setup logic is handled in the {@link #start(Stage)} method.</p>
     *
     * @param args command-line arguments passed during application startup
     */
    public static void main(String[] args) {
        launch(args);
    }
}