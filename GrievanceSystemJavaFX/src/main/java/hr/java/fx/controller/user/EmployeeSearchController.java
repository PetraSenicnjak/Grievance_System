package hr.java.fx.controller.user;

import hr.java.fx.company.model.Department;
import hr.java.fx.company.model.Employee;
import hr.java.fx.repository.DepartmentRepository;
import hr.java.fx.repository.EmployeeRepository;
import hr.java.fx.thread.RepositoryFindAllThread;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Controller for employee search functionality in the application.
 * Manages the initialization and filtering of employee data, populating the UI components dynamically.
 */
public class EmployeeSearchController {

    @FXML
    private TextField firstNameTextField;
    @FXML
    private TextField lastNameTextField;
    @FXML
    private ComboBox<String> departmentComboBox;
    @FXML
    private TableView<Employee> employeeTableView;
    @FXML
    private TableColumn<Employee, String> employeeIdColumn;
    @FXML
    private TableColumn<Employee, String> firstNameColumn;
    @FXML
    private TableColumn<Employee, String> lastNameColumn;
    @FXML
    private TableColumn<Employee, String> departmentColumn;
    @FXML
    private TableColumn<Employee, String> emailColumn;
    @FXML
    private TableColumn<Employee, ImageView> image;

    DepartmentRepository<Department> departmentRepository = new DepartmentRepository<>(Department.class);
    EmployeeRepository<Employee> employeeRepository = new EmployeeRepository<>(Employee.class);
    List<Department> departments = new ArrayList<>(departmentRepository.findAll());

    /**
     * Initializes the UI components and loads employee data into the table.
     * Sets up column values, department list, and uses a thread to fetch employee data asynchronously.
     */
    public void initialize() {
        departmentComboBox.getItems().addAll(departments.stream().map(Department::getName).toList());

        employeeIdColumn.setCellValueFactory(celldata ->
                new SimpleStringProperty(celldata.getValue().getId().toString()));

        firstNameColumn.setCellValueFactory(celldata ->
                new SimpleStringProperty(celldata.getValue().getFirstName()));

        lastNameColumn.setCellValueFactory(celldata ->
                new SimpleStringProperty(celldata.getValue().getLastName()));

        emailColumn.setCellValueFactory(celldata ->
                new SimpleStringProperty(celldata.getValue().getEmail()));

        departmentColumn.setCellValueFactory(celldata ->
                new SimpleStringProperty(celldata.getValue().getDepartment().getName()));

        image.setCellFactory(_ -> new TableCell<>() {
            private final ImageView imageView = new ImageView();

            @Override
            protected void updateItem(ImageView item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getIndex() < 0 || getIndex() >= employeeTableView.getItems().size()) {
                    setGraphic(null);
                    return;
                }
                Employee employee = employeeTableView.getItems().get(getIndex());
                String imagePath = employee.getImagePath();

                if (imagePath != null && !imagePath.isEmpty()) {
                    File file = new File(imagePath);
                    if (file.exists()) {
                        imageView.setFitHeight(60);
                        imageView.setFitWidth(50);
                        imageView.setImage(new Image(file.toURI().toString()));
                        setGraphic(imageView);
                    } else {
                        setGraphic(null);
                    }
                } else {
                    setGraphic(null);
                }
            }
        });

        List<Employee> employees = new ArrayList<>();
        RepositoryFindAllThread<Employee> thread1 = new RepositoryFindAllThread<>(employeeRepository, employees);
        try (ExecutorService executor1 = Executors.newSingleThreadExecutor()) {
        executor1.execute(() -> {
            thread1.run();

            Platform.runLater(() -> {
                ObservableList<Employee> employeesObservableList = FXCollections.observableList(employees);
                employeeTableView.setItems(employeesObservableList);
            });
        });
        }
    }

    /**
     * Filters the employee list based on user input in the search fields.
     * Applies filters for first name, last name, and department, updating the table with matching results.
     */
    public void filterEmployees() {
        List<Employee> employeesList = new ArrayList<>();
        RepositoryFindAllThread<Employee> threadFilter = new RepositoryFindAllThread<>(employeeRepository, employeesList);

        try( ExecutorService executor = Executors.newSingleThreadExecutor()) {
            executor.execute(threadFilter);
        }

        if (!firstNameTextField.getText().isEmpty()) {
            employeesList = employeesList.stream()
                    .filter(employee -> employee.getFirstName().equalsIgnoreCase(firstNameTextField.getText()))
                    .toList();
        }

        if (!lastNameTextField.getText().isEmpty()) {
            employeesList = employeesList.stream()
                    .filter(employee -> employee.getLastName().equalsIgnoreCase(lastNameTextField.getText()))
                    .toList();
        }

        if (departmentComboBox.getValue() != null && !departmentComboBox.getValue().isEmpty()) {
            employeesList = employeesList.stream()
                    .filter(e -> e.getDepartment().getName().equalsIgnoreCase(departmentComboBox
                            .getValue()))
                    .toList();
        }

        try(ExecutorService executor2 = Executors.newSingleThreadExecutor()) {
            List<Employee> finalEmployeesList = employeesList;
            executor2.execute(() -> Platform.runLater(() -> {
                ObservableList<Employee> employeesObservableList = FXCollections.observableArrayList(finalEmployeesList);
                employeeTableView.setItems(employeesObservableList);
                departmentComboBox.getSelectionModel().clearSelection();
            }));
        }
    }
}