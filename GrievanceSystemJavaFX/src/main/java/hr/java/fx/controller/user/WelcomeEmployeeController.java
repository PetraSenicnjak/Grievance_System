package hr.java.fx.controller.user;

import hr.java.fx.GrievanceSystemApplication;
import hr.java.fx.company.model.User;
import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * Controller for the welcome screen displayed to employees.
 * Handles navigation between scenes and adds visual effects to enhance the user experience.
 */
public class WelcomeEmployeeController {
    private static final Logger log = LoggerFactory.getLogger(WelcomeEmployeeController.class);

    @FXML
    private MenuBar menuBar;
    @FXML
    private MenuItem loginMenuItem;
    @FXML
    private MenuItem grievanceMenuItem;
    @FXML
    private MenuItem grievanceAddMenuItem;
    @FXML
    private MenuItem employeeMenuItem;
    @FXML
    private MenuItem companyMenuItem;
    @FXML
    private Label label;
    @FXML
    private ImageView imageView;
    @FXML
    private StackPane welcomeStackPane;

    /**
     * Initializes the welcome screen by setting up menu actions and starting the wave effect animation.
     * Displays a greeting message using the logged-in user's name.
     */
    public void initialize() {
        loginMenuItem.setOnAction(_ -> openScene("login.fxml"));
        grievanceMenuItem.setOnAction(_ -> openScene("grievanceSearchEmployee.fxml"));
        grievanceAddMenuItem.setOnAction(_ -> openScene("grievanceAddEmployee.fxml"));
        employeeMenuItem.setOnAction(_ -> openScene("employeeSearchEmployee.fxml"));
        companyMenuItem.setOnAction(_ -> openScene("companySearchEmployee.fxml"));
        if(label != null) {
        label.setText("Welcome "+ User.INSTANCE.getValue() + "!");
        }
        if(imageView != null) {
            startWaveEffect(imageView);
        }
    }

    /**
     * Changes the current scene to the specified FXML file.
     * Logs an error if the `menuBar` or its scene is not properly initialized.
     *
     * @param fxmlFile the name of the FXML file to load.
     */
    private void openScene(String fxmlFile) {
        if (menuBar == null || menuBar.getScene() == null) {
            log.error("MenuBar or scene are not initialized. Cannot open scene.");
            return;
        }
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(GrievanceSystemApplication.class.getResource(fxmlFile));
            Parent root = fxmlLoader.load();

            Stage stage = (Stage) menuBar.getScene().getWindow();

            Scene scene = new Scene(root, 900, 600);
            stage.setScene(scene);

        } catch (IOException e) {
            log.error("Error while uploading scene");
        }
    }

    /**
     * Starts an infinite wave effect animation over the provided `ImageView` element.
     * Creates periodic visual effects to enhance user interaction.
     *
     * @param imageView the `ImageView` to apply the wave effect on.
     */
    private void startWaveEffect(ImageView imageView) {
        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(0.5), _ -> createWave(imageView)));
        timeline.setCycleCount(Animation.INDEFINITE);
        timeline.play();
    }

    /**
     * Creates a single wave animation originating from the provided `ImageView`.
     * Uses scaling and fading transitions to produce a ripple effect, and removes the element after the effect ends.
     *
     * @param imageView the `ImageView` serving as the origin of the wave animation.
     */
    private void createWave(ImageView imageView) {
        Circle waveCircle = new Circle(18, Color.web("#2196F3", 0.2));
        waveCircle.setStroke(Color.web("#2196F3", 0.6));
        waveCircle.setStrokeWidth(5);
        waveCircle.setFill(null);

        double centerX = imageView.getFitWidth() / 2;
        double centerY = imageView.getFitHeight() / 2;

        waveCircle.setTranslateX(centerX-160);
        waveCircle.setTranslateY(centerY-100);

        welcomeStackPane.getChildren().add(waveCircle);
        imageView.toFront();
        waveCircle.toBack();

        ScaleTransition scale = new ScaleTransition(Duration.seconds(5), waveCircle);
        scale.setToX(10);
        scale.setToY(8);

        FadeTransition fade = new FadeTransition(Duration.seconds(4), waveCircle);
        fade.setFromValue(0.6);
        fade.setToValue(0);

        ParallelTransition waveAnimation = new ParallelTransition(scale, fade);
        waveAnimation.setOnFinished(_ -> welcomeStackPane.getChildren().remove(waveCircle));

        PauseTransition pause = new PauseTransition(Duration.seconds(1));
        pause.setOnFinished(_ -> waveAnimation.play());

        waveAnimation.play();
    }
}
