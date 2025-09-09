package hr.java.fx.controller.admin;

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
 * Controller for the welcome screen of the Resolver module in the Grievance Management System.
 * This class manages navigation between different scenes and applies visual effects to enhance the user experience.
 */
public class WelcomeResolverController {

    private static final Logger log = LoggerFactory.getLogger(WelcomeResolverController.class);

    @FXML
    private MenuBar menuBar;
    @FXML
    private MenuItem login;
    @FXML
    private MenuItem category;
    @FXML
    private MenuItem department;
    @FXML
    private MenuItem employeeSearch;
    @FXML
    private MenuItem employeeAdd;
    @FXML
    private MenuItem resolverSearch;
    @FXML
    private MenuItem grievanceSearch;
    @FXML
    private MenuItem grievanceAdd;
    @FXML
    private MenuItem companySearch;
    @FXML
    private MenuItem companyAdd;
    @FXML
    private Label label;
    @FXML
    private ImageView imageView;
    @FXML
    private StackPane welcomeStackPane;

    /**
     * Initializes the controller. Sets up the menu item event handlers for navigation,
     * displays a personalized welcome message, and starts the wave animation effect on the ImageView.
     */
    public void initialize() {
        login.setOnAction(_ -> openScene("login.fxml"));
        category.setOnAction(_ -> openScene("category.fxml"));
        department.setOnAction(_ -> openScene("department.fxml"));
        employeeSearch.setOnAction(_ -> openScene("employeeSearchResolver.fxml"));
        employeeAdd.setOnAction(_ -> openScene("employeeAdd.fxml"));
        resolverSearch.setOnAction(_ -> openScene("resolver.fxml"));
        grievanceSearch.setOnAction(_ -> openScene("grievanceSearchResolver.fxml"));
        grievanceAdd.setOnAction(_ -> openScene("grievanceAddResolver.fxml"));
        employeeSearch.setOnAction(_ -> openScene("employeeSearchResolver.fxml"));
        companySearch.setOnAction(_ -> openScene("companySearchResolver.fxml"));
        companyAdd.setOnAction(_ -> openScene("companyAdd.fxml"));
        if(label != null) {
        label.setText("Welcome "+ User.INSTANCE.getValue() + "!");
        }
        if(imageView != null) {
            startWaveEffect(imageView);
        }
    }

    /**
     * Opens the specified FXML scene in the current application window.
     *
     * @param fxmlFile Name of the FXML file to load the scene from.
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
     * Starts a wave animation effect on the specified {@link ImageView}.
     *
     * @param imageView The {@link ImageView} to apply the wave effect on.
     */
    private void startWaveEffect(ImageView imageView) {
        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(0.5), _ -> createWave(imageView)));
        timeline.setCycleCount(Animation.INDEFINITE);
        timeline.play();
    }

    /**
     * Creates and animates a circular wave around the specified {@link ImageView}.
     *
     * @param imageView The {@link ImageView} serving as the center of the wave animation.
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
