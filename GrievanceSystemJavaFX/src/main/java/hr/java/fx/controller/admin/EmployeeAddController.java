package hr.java.fx.controller.admin;

import hr.java.fx.company.exeption.EmailValidationExeption;
import hr.java.fx.company.model.Department;
import hr.java.fx.company.model.Employee;
import hr.java.fx.controller.utils.InputValidatorUtils;
import hr.java.fx.repository.DepartmentRepository;
import hr.java.fx.repository.EmployeeRepository;
import hr.java.fx.thread.RepositoryFindAllThread;
import hr.java.fx.thread.RepositorySaveThread;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Controller responsible for adding a new employee.
 * The user can input employee details, validate the input, and save the employee's data to the repository.
 * Additionally, it allows the user to upload an employee's image.
 */
public class EmployeeAddController {
    private static final Logger log = LoggerFactory.getLogger(EmployeeAddController.class);

    @FXML
    private TextField employeeFirstNameTextField;
    @FXML
    private TextField employeeLastNameTextField;
    @FXML
    private TextField employeeEmailTextField;
    @FXML
    private ComboBox<String> employeeDepartmentComboBox;
    @FXML
    private File uploadImageFile;
    @FXML
    private Label uploadImageLabel;

    DepartmentRepository<Department> departmentRepository = new DepartmentRepository<>(Department.class);
    List<Department> departments = new ArrayList<>();

    /**
     * Initializes the controller by loading all available departments
     * and populating the department combo box.
     */
    public void initialize() {
        RepositoryFindAllThread<Department> thread = new RepositoryFindAllThread<>(departmentRepository, departments);
        try(ExecutorService executor = Executors.newSingleThreadExecutor()) {
            executor.execute(() -> {
                thread.run();

                Platform.runLater(() -> employeeDepartmentComboBox.getItems()
                        .setAll(departments.stream().map(Department::getName).toList()));
            });
        }
    }

    /**
     * Validates the input fields, creates an Employee object, and saves it to the repository.
     * If any validation fails, an error alert is shown.
     */
    public void addEmployee() {
        StringBuilder errorMessages = new StringBuilder();

        String firstName = employeeFirstNameTextField.getText();
        if(firstName == null || firstName.isEmpty()) {
            errorMessages.append("First name cannot be empty.\n");
        }

        String lastName = employeeLastNameTextField.getText();
        if(lastName == null || lastName.isEmpty()) {
            errorMessages.append("Last name cannot be empty.\n");
        }

        String email = employeeEmailTextField.getText();
        if(email == null || email.isEmpty()) {
            errorMessages.append("Email cannot be empty.\n");
        } else {
            try {
                InputValidatorUtils.isValidEmail(email);
            } catch (EmailValidationExeption e) {
                errorMessages.append("Email is not valid.\n");
                employeeEmailTextField.clear();
                log.error("Email validation failed.", e);
            }
        }

        String departmentString = employeeDepartmentComboBox.getValue();
        if(departmentString == null || departmentString.isEmpty()) {
            errorMessages.append("Department must be chosen.\n");
        }

        if(uploadImageFile == null) {
            errorMessages.append("Image must be uploaded.\n");
        }

        if(!errorMessages.isEmpty()) {
            showErrorAlert(errorMessages);
            log.error("Error while saving employee: {}", errorMessages);
        } else {
            Department department = departments.stream()
                    .filter(g -> g.getName().equalsIgnoreCase(departmentString))
                    .findFirst()
                    .orElse(null);

            assert uploadImageFile != null;
            Employee employee = new Employee(firstName, lastName, department, email, uploadImageFile.getAbsolutePath());

            EmployeeRepository<Employee> employeeRepository = new EmployeeRepository<>(Employee.class);
            RepositorySaveThread<Employee> thread = new RepositorySaveThread<>(employeeRepository, employee);
            try(ExecutorService executor = Executors.newSingleThreadExecutor()) {
                executor.execute(() -> {
                    thread.run();

                    Platform.runLater(() -> {
                        showInformationAlert();
                        log.info("Employee saved: {}", employee.getFirstName() + " " + employee.getLastName());
                        employeeFirstNameTextField.clear();
                        employeeLastNameTextField.clear();
                        employeeEmailTextField.clear();
                    });
                });
            }
        }
    }

    /**
     * Displays an error alert containing the provided error messages.
     *
     * @param errorMessages A {@link StringBuilder} containing error messages
     */
    private void showErrorAlert(StringBuilder errorMessages) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error while saving employee");
        alert.setHeaderText("Employee " + employeeFirstNameTextField.getText() + " cannot be saved");
        alert.setContentText(errorMessages.toString());
        alert.showAndWait();
    }

    /**
     * Displays a success alert after an employee object is successfully saved.
     */
    private void showInformationAlert() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Employee saved");
        alert.setHeaderText("Employee " + employeeFirstNameTextField.getText() + " saved");
        String sb = "Employee:\n First name: " + employeeFirstNameTextField.getText()
                + "\nLast name: " + employeeLastNameTextField.getText()
                + "\nEmail: " + employeeEmailTextField.getText()
                + "\nDepartment: " + employeeDepartmentComboBox.getValue();
        alert.setContentText(sb);
        alert.showAndWait();
    }

    /**
     * Opens a file chooser for the user to select an image file, updates the UI label with the filename.
     */
    public void uploadImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Image", "*.png"));
        uploadImageFile = fileChooser.showOpenDialog(null);
        if (uploadImageFile != null) {
            uploadImageLabel.setText(uploadImageFile.getName());
        }
        else {
            uploadImageLabel.setText("No image selected");
        }
    }
}