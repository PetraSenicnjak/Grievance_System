package hr.java.fx.controller;

import hr.java.fx.GrievanceSystemApplication;
import hr.java.fx.company.model.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Controller class responsible for managing the login functionality of the Grievance System Application.
 * This class handles user authentication, scene transitions based on roles, and error handling
 * during unsuccessful login attempts.
 * Handles interaction with the UI from the FXML file and manages user login data.
 * Uses the `User` singleton to store role-specific information.
 */
public class LoginController {

    private static final Logger logger = LoggerFactory.getLogger(LoginController.class);

    @FXML
    private TextField usernameTextField;
    @FXML
    private PasswordField passwordPasswordField;
    @FXML
    private Button loginButton;

    private final Map<String, String> users = new HashMap<>();

    /**
     * Initializes the controller by loading user credentials from a file.
     */
    public void initialize() {
        loadUsersFromFile();
    }

    /**
     * Handles user login action.
     * Authenticates the user and redirects them to their respective scene based on their role.
     * Displays an error alert if login fails.
     */
    public void login() {
        String username = usernameTextField.getText();
        String password = passwordPasswordField.getText();

        if (authenticate(username, password)) {
            logger.info("User login successful: {}", username);
            User.INSTANCE.setValue(username);
            if(username.equalsIgnoreCase("admin")) {
                openScene("welcomeResolver.fxml");
            } else if(username.equalsIgnoreCase("user")) {
                openScene("welcomeEmployee.fxml");
            } else if(username.equalsIgnoreCase("developer")) {
                openScene("developerChanges.fxml");
            }

        } else {
            logger.info("User login unsuccessful: {}", username);
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Unsuccessful Login");
            alert.setHeaderText("Wrong username or password!");
            alert.setContentText("Unsuccessful login. Please check your username and password.");
            alert.showAndWait();
            usernameTextField.clear();
            passwordPasswordField.clear();
        }
    }

    /**
     * Opens a new scene based on the provided FXML file name.
     *
     * @param fxmlFile Name of the FXML file to load.
     */
    private void openScene(String fxmlFile) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(GrievanceSystemApplication.class.getResource(fxmlFile));
            Parent root = fxmlLoader.load();

            Stage stage = (Stage) loginButton.getScene().getWindow();

            Scene scene = new Scene(root, 900, 600);
            stage.setScene(scene);

        } catch (IOException e) {
            logger.error("Error while uploading scene: {}", fxmlFile);
        }
    }

    /**
     * Loads user credentials from the file and populates the in-memory user map.
     * Expected file format: `username:hashed_password` per line.
     */
    private void loadUsersFromFile() {
        try (BufferedReader reader = new BufferedReader(new FileReader("dat/users.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(":");
                if (parts.length == 2) {
                    users.put(parts[0], parts[1]);
                }
            }
        } catch (IOException e) {
            logger.error(String.valueOf(e));
        }
    }

    /**
     * Authenticates the user by verifying the provided password against the hashed password.
     *
     * @param username The username entered by the user.
     * @param password The plaintext password entered by the user.
     * @return         true if the user is authenticated successfully, false otherwise.
     */
    private boolean authenticate(String username, String password) {
        if(users.containsKey(username)) {
            String storedHash = users.get(username);
            return storedHash != null && BCrypt.checkpw(password, storedHash);
        }
        return false;
    }
}
