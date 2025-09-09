package hr.java.fx.controller.admin;

import hr.java.fx.company.model.Address;
import hr.java.fx.company.model.Company;
import hr.java.fx.company.model.Department;
import hr.java.fx.company.model.Employee;
import hr.java.fx.repository.AddressRepository;
import hr.java.fx.repository.CompanyRepository;
import hr.java.fx.repository.DepartmentRepository;
import hr.java.fx.repository.EmployeeRepository;
import hr.java.fx.thread.RepositorySaveThread;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * Controller used for adding new companies in the application.
 * Handles initialization of components, data population, input validation,
 * and saving the company to the repository.
 */
public class CompanyAddController {
    private static final Logger log = LoggerFactory.getLogger(CompanyAddController.class);

    @FXML
    private TextField companyNameTextField;
    @FXML
    private ComboBox<String> addressComboBox;
    @FXML
    private TextField phoneNumberTextField;
    @FXML
    private ListView<CheckBox> departmentsListView;
    @FXML
    private ListView<CheckBox> employeeListView;

    AddressRepository<Address> addressRepository = new AddressRepository<>(Address.class);
    DepartmentRepository<Department> departmentRepository = new DepartmentRepository<>(Department.class);
    EmployeeRepository<Employee> employeeRepository = new EmployeeRepository<>(Employee.class);
    String phoneRegex = "^\\+[1-9]\\d{7,14}$";

    Map<String, Long> departmentMap = new HashMap<>();
    Map<String, Long> employeeMap = new HashMap<>();

    /**
     * Initializes the controller components and populates UI elements with data.
     * Loads addresses, departments, and employees from the repositories and updates the ComboBox and ListViews.
     */
    public void initialize() {
        addressComboBox.getItems().addAll(addressRepository.findAll().stream()
                .map(Address::getStreet)
                .toList());

        List<Department> departmentList = departmentRepository.findAll();
        for(Department department : departmentList) {
            departmentMap.put(department.getName(), department.getId());
            CheckBox checkBox = new CheckBox(department.getName());
            departmentsListView.getItems().add(checkBox);
        }

        List<Employee> employeeList = employeeRepository.findAll();
        for(Employee employee : employeeList) {
            employeeMap.put(employee.getFirstName(), employee.getId());
            CheckBox checkBox = new CheckBox(employee.getFirstName());
            employeeListView.getItems().add(checkBox);
        }
    }

    /**
     * Handles the creation of a new company.
     * Performs input validation, creates a new Company object,
     * and saves it using a background thread. Success or error messages are displayed to the user.
     */
    public void addNewCompany() {
        StringBuilder errorMessages = validateInput();

        if (!errorMessages.isEmpty()) {
            showErrorDialog(errorMessages.toString());
            log.error("Error while saving company: {}", errorMessages);
            return;
        }

        Address address = findAddress(addressComboBox.getValue());
        List<Department> companyDepartments = getSelectedDepartments();
        List<Employee> companyEmployees = getSelectedEmployees();
        String phone = phoneNumberTextField.getText();
        if(phone != null && !phone.matches(phoneRegex)) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error while entering phone number");
            alert.setHeaderText("Invalid phone number.");
            alert.setContentText("Please enter a valid international format (e.g. +123456789).");
            alert.showAndWait();
            return;
        }

        Company company = new Company(companyNameTextField.getText(), address, phone,
                companyEmployees, companyDepartments);

        CompanyRepository<Company> companyRepository = new CompanyRepository<>(Company.class);
        RepositorySaveThread<Company> thread = new RepositorySaveThread<>(companyRepository, company);
        try(ExecutorService executor = Executors.newSingleThreadExecutor()) {
            executor.execute(() -> {
                thread.run();

                Platform.runLater(() -> {
                    showSuccessDialog(company);
                    clearInputFields();
                });

            });
        }
        log.info("New company created");
    }

    /**
     * Validates the user input before creating a new company.
     * Ensures all fields are filled and meet the required criteria.
     *
     * @return A StringBuilder containing error messages, if any.
     */
    private StringBuilder validateInput() {
        StringBuilder errors = new StringBuilder();

        if (companyNameTextField.getText().isEmpty()) {
            errors.append("Name cannot be empty.\n");
        }
        if (addressComboBox.getValue() == null || addressComboBox.getValue().isEmpty()) {
            errors.append("Address must be selected.\n");
        }
        if (phoneNumberTextField.getText().isEmpty())  {
            errors.append("Phone number cannot be empty.\n");
        } else if(phoneNumberTextField.getText() != null && !phoneNumberTextField.getText().matches(phoneRegex)) {
            errors.append("Invalid phone number. Please enter a valid international format (e.g. +123456789).\n");
        }
        if (departmentsListView.getItems().stream().noneMatch(CheckBox::isSelected)) {
            errors.append("Departments must be selected.\n");
        }
        if (employeeListView.getItems().stream().noneMatch(CheckBox::isSelected)) {
            errors.append("Employees must be selected.\n");
        }

        return errors;
    }

    /**
     * Finds an address object by its name (street name).
     *
     * @param  address The name of the address to search for.
     * @return The matching Address object or null if not found.
     */
    private Address findAddress(String address) {
        return addressRepository.findAll().stream()
                .filter(a -> a.getStreet().equals(address))
                .findFirst()
                .orElse(null);
    }

    /**
     * Retrieves the list of selected departments from the checkbox list.
     *
     * @return A list of selected Department objects.
     */
    private List<Department> getSelectedDepartments() {
        return departmentsListView.getItems().stream()
                .filter(CheckBox::isSelected)
                .map(checkBox -> departmentMap.get(checkBox.getText()))
                .filter(Objects::nonNull)
                .map(id -> departmentRepository.findAll().stream()
                        .filter(d -> Objects.equals(d.getId(), id))
                        .findFirst()
                        .orElse(null))
                .filter(Objects::nonNull)
                .toList();
    }

    /**
     * Retrieves the list of selected employees from the checkbox list.
     *
     * @return A list of selected Employee objects.
     */
    private List<Employee> getSelectedEmployees() {
        return employeeListView.getItems().stream()
                .filter(CheckBox::isSelected)
                .map(checkBox -> employeeMap.get(checkBox.getText()))
                .filter(Objects::nonNull)
                .map(id -> employeeRepository.findAll().stream()
                        .filter(e -> Objects.equals(e.getId(), id))
                        .findFirst()
                        .orElse(null))
                .filter(Objects::nonNull)
                .toList();
    }

    /**
     * Displays an error dialog with the provided content.
     *
     * @param content The error message content to display.
     */
    private void showErrorDialog(String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error while saving company");
        alert.setHeaderText("Company is not saved.");
        alert.setContentText(content);
        alert.showAndWait();
    }

    /**
     * Displays a success dialog with the details of the saved company.
     *
     * @param company The saved Company object.
     */
    private void showSuccessDialog(Company company) {
        String details = "Company:  \n" +
                "Name: " + company.getName() + "\n" +
                "Address: " + company.getAddress() + "\n" +
                "Phone: " + company.getPhone() + "\n" +
                "Departments: " + company.getDepartments().stream()
                        .map(Department::getName)
                        .collect(Collectors.joining(", ")) + "\n" +
                "Employees: " + company.getEmployees().stream()
                        .map(Employee::getFirstName)
                        .collect(Collectors.joining(", "));

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Company added.");
        alert.setHeaderText("Company " + company.getName() + " is saved");
        alert.setContentText(details);
        alert.showAndWait();
    }

    /**
     * Clears all input fields and resets the selection in the UI.
     */
    private void clearInputFields() {
        companyNameTextField.clear();
        phoneNumberTextField.clear();
        addressComboBox.setValue(null);
        departmentsListView.getItems().forEach(checkBox -> checkBox.setSelected(false));
        employeeListView.getItems().forEach(checkBox -> checkBox.setSelected(false));
    }
}
