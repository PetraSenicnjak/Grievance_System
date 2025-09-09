package hr.java.fx.controller.utils;

import hr.java.fx.company.exeption.EmailValidationExeption;
import hr.java.fx.company.model.Department;
import hr.java.fx.company.model.Employee;
import hr.java.fx.repository.EmployeeRepository;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;


public class EditEmployeeUtils {

    private static final Logger log = LoggerFactory.getLogger(EditEmployeeUtils.class);
    static EmployeeRepository<Employee> employeeRepository = new EmployeeRepository<>(Employee.class);

    /**
     * Provides functionality for editing an existing employee from the TableView.
     * Displays a dialog with employee details, validates input, and updates the repository if confirmed.
     */
    public static void editEmployee(TableView<Employee> employeeTableView, List<Department> departments) {
        Employee employeeOld = employeeTableView.getSelectionModel().getSelectedItem();
        if (employeeOld == null) return;

        Dialog<Employee> dialog = createEmployeeEditDialog(employeeOld, departments);
        Optional<Employee> result = dialog.showAndWait();

        result.ifPresent(updatedEmployee -> {
            employeeRepository.update(updatedEmployee);
            employeeTableView.refresh();
            log.info("Employee edited: {} {}", updatedEmployee.getFirstName(), updatedEmployee.getLastName());
        });
    }

    /**
     * Creates a dialog for editing an employee.
     *
     * @param employeeOld the employee to edit
     * @param departments the list of available departments
     * @return a configured Dialog<Employee> instance
     */
    private static Dialog<Employee> createEmployeeEditDialog(Employee employeeOld, List<Department> departments) {
        Dialog<Employee> dialog = new Dialog<>();
        dialog.setTitle("Edit Employee");

        TextField firstNameField = new TextField(employeeOld.getFirstName());
        TextField lastNameField = new TextField(employeeOld.getLastName());
        TextField emailField = new TextField(employeeOld.getEmail());
        ComboBox<String> departmentComboBox = DepartmentMethodsHelper.createDepartmentComboBox(employeeOld);

        VBox dialogContent = createDialogContent(firstNameField, lastNameField, emailField, departmentComboBox);
        dialog.getDialogPane().setContent(dialogContent);

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        dialog.setResultConverter(button -> {
            if (button == saveButtonType) {
                return validateAndUpdateEmployee(employeeOld, firstNameField, lastNameField,
                        emailField, departmentComboBox, departments);
            }
            return null;
        });

        return dialog;
    }

    /**
     * Creates the content layout of the employee edit dialog.
     */
    private static VBox createDialogContent(TextField firstNameField, TextField lastNameField,
                                            TextField emailField, ComboBox<String> departmentComboBox) {
        return new VBox(10,
                new Label("First Name:"), firstNameField,
                new Label("Last Name:"), lastNameField,
                new Label("Department:"), departmentComboBox,
                new Label("Email:"), emailField
        );
    }

    /**
     * Validates user input and updates the given employee if input is correct.
     *
     * @param employeeOld the employee to update
     * @return the updated employee or null if validation fails
     */
    private static Employee validateAndUpdateEmployee(Employee employeeOld,
                                                      TextField firstNameField,
                                                      TextField lastNameField,
                                                      TextField emailField,
                                                      ComboBox<String> departmentComboBox,
                                                      List<Department> departments) {
        try {
            StringBuilder error = new StringBuilder();

            if (emailField.getText().isEmpty()) {
                error.append("Email field cannot be empty\n");
            } else {
                String email = emailField.getText();
                InputValidatorUtils.isValidEmail(email);
                employeeOld.setEmail(email);
            }

            if (firstNameField.getText().isEmpty()) {
                error.append("First name field cannot be empty\n");
            } else {
                employeeOld.setFirstName(firstNameField.getText());
            }

            if (lastNameField.getText().isEmpty()) {
                error.append("Last name field cannot be empty\n");
            } else {
                employeeOld.setLastName(lastNameField.getText());
            }

            if (departmentComboBox.getValue() != null) {
                departments.stream()
                        .filter(d -> d.getName().equalsIgnoreCase(departmentComboBox.getValue()))
                        .findFirst()
                        .ifPresent(employeeOld::setDepartment);
            }

            if (!error.isEmpty()) {
                showErrorAlert("Error while updating Employee", error.toString());
                return null;
            }

            return employeeOld;
        } catch (EmailValidationExeption e) {
            showErrorAlert("Invalid Email", "Please enter a valid email address.");
            log.error("Email validation failed", e);
            emailField.clear();
            return null;
        }
    }

    /**
     * Displays an error alert with the given title and message.
     */
    private static void showErrorAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText("");
        alert.setContentText(message);
        alert.showAndWait();
    }


    private EditEmployeeUtils() {}
}
