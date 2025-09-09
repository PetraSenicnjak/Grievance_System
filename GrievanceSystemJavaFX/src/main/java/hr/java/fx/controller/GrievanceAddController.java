package hr.java.fx.controller;

import hr.java.fx.company.enumeration.Status;
import hr.java.fx.company.exeption.EmployeeNotFoundException;
import hr.java.fx.company.model.*;
import hr.java.fx.repository.CategoryRepository;
import hr.java.fx.repository.EmployeeRepository;
import hr.java.fx.repository.GrievanceRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Controller for adding new grievances.
 * Manages the input validation, fetching necessary data from repositories, and saving new grievances to the database.
 * Provides user feedback in the form of alerts for both errors and successful operations.
 */
public class GrievanceAddController {
    private static final Logger log = LoggerFactory.getLogger(GrievanceAddController.class);

    @FXML
    private ComboBox<String> grievanceCategoryComboBox;
    @FXML
    private ComboBox<String> grievanceEmployeeComboBox;
    @FXML
    private TextField grievanceDescriptionTextField;

    CategoryRepository<Category> categoryRepository = new CategoryRepository<>(Category.class);
    EmployeeRepository<Employee> employeeRepository = new EmployeeRepository<>(Employee.class);
    List<Category> categories = categoryRepository.findAll();
    List<Employee> employees = employeeRepository.findAll();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy.");

    /**
     * Initializes the combo boxes for selecting grievance category and employee,
     * populating them with data from repositories.
     */
    public void initialize() {
        grievanceCategoryComboBox.getItems().addAll(categories.stream().map(Category::getName).toList());
        grievanceEmployeeComboBox.getItems().addAll(employees.stream().map(Employee::getFirstName).toList());
    }

    /**
     * Handles the creation of a new grievance.
     * Validates user input, identifies corresponding entities from data repositories, and saves the new grievance.
     * Provides error feedback for invalid input or missing employees and confirmation for successful creation.
     */
    public void addNewGrievance() {
        StringBuilder errorMessage = new StringBuilder();

        String description = grievanceDescriptionTextField.getText();
        if(description == null || description.isEmpty()) {
            errorMessage.append("Description cannot be empty\n");
        }

        String categoryString = grievanceCategoryComboBox.getValue();
        if(categoryString == null || categoryString.isEmpty()) {
            errorMessage.append("Category must be chosen\n");
        }

        String employeeString = grievanceEmployeeComboBox.getValue();
        if(employeeString == null || employeeString.isEmpty()) {
            errorMessage.append("Employee must be chosen\n");
        }

        if(!errorMessage.isEmpty()) {
            showErrorAlert(errorMessage);
            log.error("Error while saving grievance: {}", errorMessage);
        } else {
            try {
                Category category = categories.stream()
                        .filter(c -> c.getName().equalsIgnoreCase(categoryString))
                        .findFirst()
                        .orElse(null);

                Employee employee = findEmployeeByName(employeeString);

                Grievance grievance = new Grievance.GrievanceBuilder()
                        .setCategory(category)
                        .setEmployee(employee)
                        .setDescription(description)
                        .setStatus(Status.OPEN)
                        .setCreatedDate(LocalDate.now())
                        .build();

                GrievanceRepository grievanceRepository = new GrievanceRepository();
                grievanceRepository.save(grievance);
                showInformationAlert();
                grievanceDescriptionTextField.clear();
                Notification notification = new Notification("New grievance submitted!", LocalDateTime.now());
                log.info(notification.message());

            } catch (EmployeeNotFoundException e) {
                log.error("Employee not found", e);
            }
        }
    }

    /**
     * Displays an error alert with the given message.
     *
     * @param errorMessage StringBuilder containing error details.
     */
    private void showErrorAlert(StringBuilder errorMessage) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error while adding grievance");
        alert.setHeaderText("Grievance is not saved");
        alert.setContentText(errorMessage.toString());
        alert.showAndWait();
    }

    /**
     * Displays an information alert when a grievance is successfully saved.
     */
    private void showInformationAlert() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Grievance saved");
        alert.setHeaderText("Grievance is successfully saved");
        String s = "Grievance:\nCategory: " + grievanceCategoryComboBox.getValue()
                + "\nEmployee: " + grievanceEmployeeComboBox.getValue()
                + "\nDescription: " + grievanceDescriptionTextField.getText()
                + "\nStatus: " + Status.OPEN
                + "\nCreated date: " + LocalDate.now().format(formatter);
        alert.setContentText(s);
        alert.showAndWait();
    }

    /**
     * Finds an employee by their name.
     *
     * @param  employeeName              the name of the employee.
     * @return                           the matching Employee object.
     * @throws EmployeeNotFoundException if no employee is found with the given name.
     */
    private Employee findEmployeeByName(String employeeName) throws EmployeeNotFoundException {
        return employees.stream()
                .filter(e -> e.getFirstName().equalsIgnoreCase(employeeName))
                .findFirst()
                .orElseThrow(() -> new EmployeeNotFoundException("Employee '" + employeeName + "' not found"));
    }
}