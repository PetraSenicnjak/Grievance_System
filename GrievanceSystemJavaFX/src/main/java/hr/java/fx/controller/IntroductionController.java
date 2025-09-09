package hr.java.fx.controller;

import hr.java.fx.GrievanceSystemApplication;
import hr.java.fx.company.model.Resolver;
import hr.java.fx.repository.ResolverRepository;
import hr.java.fx.utils.ResolverDataRefresher;
import hr.java.fx.utils.ResolverService;
import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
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
 * Controller for the introduction screen of the application.
 * Provides navigation to the login scene and visual aspects with a wave effect animation.
 */
public class IntroductionController {

    private static final Logger log = LoggerFactory.getLogger(IntroductionController.class);

    @FXML
    private MenuBar menuBar;
    @FXML
    private MenuItem loginMenuItem;
    @FXML
    private ImageView imageView;
    @FXML
    private StackPane welcomeStackPane;

    private ResolverDataRefresher dataRefresher;

    /**
     * Initializes the controller by setting up the login menu action and starting the wave animation effect.
     */
    public void initialize(Stage primaryStage) {
        loginMenuItem.setOnAction(_ -> openScene());
        startWaveEffect(imageView);

        ResolverRepository<Resolver> resolverRepository = new ResolverRepository<>(Resolver.class);
        ResolverService resolverService = new ResolverService(resolverRepository);

        dataRefresher = new ResolverDataRefresher(resolverService, primaryStage);
        dataRefresher.startRefreshing();
    }

    /**
     * Opens the login scene.
     * Handles potential errors where the menu bar or scene is uninitialized.
     */
    private void openScene() {
        if (menuBar == null || menuBar.getScene() == null) {
            log.error("MenuBar or scene are not initialized. Cannot open scene.");
            return;
        }
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(GrievanceSystemApplication.class.getResource("login.fxml"));
            Parent root = fxmlLoader.load();

            Stage stage = (Stage) menuBar.getScene().getWindow();

            Scene scene = new Scene(root, 900, 600);
            stage.setScene(scene);

        } catch (IOException e) {
            log.error("Error while uploading scene");
        }
    }

    /**
     * Starts an infinite wave animation around the provided ImageView.
     *
     * @param imageView The ImageView to enhance with the wave animation.
     */
    private void startWaveEffect(ImageView imageView) {
        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(0.5), _ -> createWave(imageView)));
        timeline.setCycleCount(Animation.INDEFINITE);
        timeline.play();
    }

    /**
     * Creates a single wave animation originating from the provided ImageView.
     * The animation involves scaling and fading transitions, creating a ripple effect.
     * The circle is automatically removed after the animation ends.
     *
     * @param imageView The ImageView serving as the origin of the wave animation.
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

    public void onClose() {
        dataRefresher.stopRefreshing();
    }
}