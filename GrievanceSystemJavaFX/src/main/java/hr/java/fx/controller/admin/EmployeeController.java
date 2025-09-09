package hr.java.fx.controller.admin;


import hr.java.fx.company.exeption.RepositoryAccessExeption;
import hr.java.fx.company.model.Department;
import hr.java.fx.company.model.Employee;

import hr.java.fx.controller.utils.EditEmployeeUtils;

import hr.java.fx.controller.utils.MethodsHelper;
import hr.java.fx.repository.DepartmentRepository;
import hr.java.fx.repository.EmployeeRepository;
import hr.java.fx.thread.ExecutorServiceManager;
import hr.java.fx.thread.RepositoryFindAllThread;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Controller responsible for managing the employee table view, including filtering, editing, and deleting employees.
 * It also links employees to respective departments and ensures valid email handling during employee updates or creation.
 */
public class EmployeeController {
    private static final Logger log = LoggerFactory.getLogger(EmployeeController.class);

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
    List<Department> departments = departmentRepository.findAll();
    static EmployeeRepository<Employee> employeeRepository = new EmployeeRepository<>(Employee.class);
    List<Employee> employees = new ArrayList<>();
    private static final ExecutorService executorServiceManager = ExecutorServiceManager.getInstance().getExecutorService();


    /**
     * Initializes the EmployeeController, setting up department combo box, employee table columns,
     * and filtering options. Also fetches the initial employee data and populates the table.
     */
    public void initialize() {
        departmentComboBox.getItems().addAll(departments.stream().map(Department::getName).toList());
        initializeTableColumns();
        MethodsHelper.initializeImageColumn(employeeTableView, image);
        initializeContextMenu();

        RepositoryFindAllThread<Employee> thread = new RepositoryFindAllThread<>(employeeRepository, employees);
        executorServiceManager.submit(() -> {
            thread.run();

            Platform.runLater(() -> {
                ObservableList<Employee> employeesObservableList = FXCollections.observableList(employees);
                employeeTableView.setItems(employeesObservableList);
            });
        });
    }

    /**
     * Maps employee fields (ID, first name, last name, email, department, etc.)
     * to the corresponding table columns.
     */
    private void initializeTableColumns() {
        employeeIdColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getId().toString()));

        firstNameColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getFirstName()));

        lastNameColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getLastName()));

        emailColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getEmail()));

        departmentColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getDepartment().getName()));
    }

    /**
     * Adds a context menu to the employee table to allow easy access for editing or deleting employees.
     */
    private void initializeContextMenu() {
        ContextMenu contextMenu = new ContextMenu();
        MenuItem editItem = new MenuItem("Edit");
        editItem.setOnAction(_ -> EditEmployeeUtils.editEmployee(employeeTableView, departments));
        contextMenu.getItems().add(editItem);
        MenuItem deleteItem = new MenuItem("Delete");
        deleteItem.setOnAction(_ -> deleteEmployee());
        contextMenu.getItems().add(deleteItem);

        employeeTableView.setContextMenu(contextMenu);
        employeeTableView.setRowFactory(_ -> {
            TableRow<Employee> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (!row.isEmpty())
                    employeeTableView.getContextMenu().show(row, event.getScreenX(), event.getScreenY());
            });
            return row;
        });
    }

    /**
     * Filters the employee table based on the entered first name, last name, and selected department.
     * Updates the table based on the applied filters.
     */
    public void filterEmployees() {
        List<Employee> employeesList = new ArrayList<>();
        RepositoryFindAllThread<Employee> threadFilter = new RepositoryFindAllThread<>(employeeRepository, employeesList);

        try (ExecutorService executor = Executors.newSingleThreadExecutor()) {
            executor.execute(() -> {
                threadFilter.run();

                List<Employee> filteredList = employeesList.stream()
                        .filter(e -> firstNameTextField.getText().isEmpty() || e.getFirstName()
                                .equalsIgnoreCase(firstNameTextField.getText()))
                        .filter(e -> lastNameTextField.getText().isEmpty() || e.getLastName()
                                .equalsIgnoreCase(lastNameTextField.getText()))
                        .filter(e -> departmentComboBox.getValue() == null || departmentComboBox.getValue()
                                .isEmpty() || e.getDepartment().getName().equalsIgnoreCase(departmentComboBox.getValue()))
                        .toList();

                Platform.runLater(() -> {
                    employeeTableView.setItems(FXCollections.observableArrayList(filteredList));
                    departmentComboBox.getSelectionModel().clearSelection();
                });
            });
        }
    }

    /**
     * Deletes the selected employee, with the user's confirmation, and updates the table.
     */
    private void deleteEmployee() throws RepositoryAccessExeption {
        Employee employee = employeeTableView.getSelectionModel().getSelectedItem();
        if(employee != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Delete Employee");
            alert.setHeaderText("Delete Employee");
            alert.setContentText("Are you sure you want to delete this employee?");
            alert.getButtonTypes().setAll(ButtonType.YES, ButtonType.NO);
            Optional<ButtonType> result = alert.showAndWait();

            if (result.isPresent() && result.get() == ButtonType.YES) {
                employeeRepository.delete(employee);
                filterEmployees();
                log.info("Employee deleted");
            }
        }
    }
}