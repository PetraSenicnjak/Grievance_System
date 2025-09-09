package hr.java.fx.controller.admin;

import hr.java.fx.company.generic.FilterByCriteriaGeneric;
import hr.java.fx.company.model.Department;
import hr.java.fx.repository.DepartmentRepository;
import hr.java.fx.thread.RepositoryFindAllThread;
import hr.java.fx.thread.RepositorySaveThread;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Predicate;

/**
 * Controller class for managing departments in the application.
 * Provides functionalities to list, filter, and create new departments.
 */
public class DepartmentController {
    private static final Logger log = LoggerFactory.getLogger(DepartmentController.class);

    @FXML
    private ComboBox<String> departmentNameComboBox;
    @FXML
    private TableView<Department> departmentTableView;
    @FXML
    private TableColumn<Department, String> departmentNameColumn;
    @FXML
    private TableColumn<Department, String> departmentIdColumn;
    @FXML
    private TableColumn<Department, String> departmentDescriptionColumn;
    @FXML
    private TextField departmentNameTextField;
    @FXML
    private TextField departmentDescriptionTextField;

    DepartmentRepository<Department> departmentRepository = new DepartmentRepository<>(Department.class);
    List<Department> departmentList = new ArrayList<>();

    /**
     * Initializes the controller.
     * Loads department data from the repository and populates the table and combobox.
     */
    public void initialize() {
        departmentDescriptionColumn.setCellValueFactory(celldata ->
                new SimpleStringProperty(celldata.getValue().getDescription()));

        departmentIdColumn.setCellValueFactory(celldata ->
                new SimpleStringProperty(String.valueOf(celldata.getValue().getId())));

        departmentNameColumn.setCellValueFactory(celldata ->
                new SimpleStringProperty(celldata.getValue().getName()));

        RepositoryFindAllThread<Department> thread = new RepositoryFindAllThread<>(departmentRepository, departmentList);
        try(ExecutorService executor = Executors.newSingleThreadExecutor()) {
            executor.execute(() -> {
                thread.run();

                Platform.runLater(() -> {
                    ObservableList<Department> observableList = FXCollections.observableArrayList(departmentList);
                    departmentTableView.setItems(observableList);

                    departmentNameComboBox.getItems().setAll(
                            departmentList.stream().map(Department::getName).toList()
                    );
                });
            });
            executor.shutdown();        }
    }


    /**
     * Filters the department list based on the selected department name from the combo box.
     */
    public void filterDepartment() {
        RepositoryFindAllThread<Department> thread = new RepositoryFindAllThread<>(departmentRepository, departmentList);
        try(ExecutorService executor = Executors.newSingleThreadExecutor()) {
            executor.execute(() -> {
                thread.run();

                Platform.runLater(() -> {
                    List<Department> filtered = getFilteredDepartments();
                    departmentTableView.setItems(FXCollections.observableArrayList(filtered));
                    departmentNameComboBox.getSelectionModel().clearSelection();
                });
            });
            executor.shutdown();
        }
    }

    /**
     * Retrieves a filtered list of departments based on the selected department name
     * from the combo box. If no name is selected, returns all departments.
     *
     * @return a list of departments matching the filter criteria or all departments if no filter is applied
     */
    private List<Department> getFilteredDepartments() {
        String departmentName = departmentNameComboBox.getValue();
        List<Department> filteredDepartments = new ArrayList<>(departmentList);

        if (departmentName != null && !departmentName.isEmpty()) {
            Predicate<Department> predicate = c -> c.getName().toLowerCase().contains(departmentName.toLowerCase());
            FilterByCriteriaGeneric<Department> filter = new FilterByCriteriaGeneric<>(departmentList, predicate);
            filteredDepartments = filter.getList();
        }
        return filteredDepartments;
    }

    /**
     * Adds a new department to the repository.
     * Validates input fields and, if valid, saves the department in the repository
     * and displays a success message.
     */
    public void addNewDepartment() {
        StringBuilder errorMessage = new StringBuilder();

        if (departmentNameTextField.getText().isEmpty()) {
            errorMessage.append("Department name cannot be empty.\n");
        }

        if (departmentDescriptionTextField.getText().isEmpty()) {
            errorMessage.append("Department description cannot be empty.\n");
        }

        if (!errorMessage.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error while saving department");
            alert.setHeaderText("Department is not saved.");
            alert.setContentText(errorMessage.toString());
            alert.showAndWait();
            log.error("Error while saving department: {}", errorMessage);
        } else {
            Department department = new Department(departmentNameTextField.getText(),
                    departmentDescriptionTextField.getText());
            RepositorySaveThread<Department> thread = new RepositorySaveThread<>(departmentRepository, department);
            try(ExecutorService executor = Executors.newSingleThreadExecutor()) {
                executor.execute(() -> {
                    thread.run();
                    Platform.runLater(() -> {
                        String s = "Department:\nName: " + department.getName()
                                + "\nDescription: " + department.getDescription();

                        Alert alert = new Alert(Alert.AlertType.INFORMATION);
                        alert.setTitle("Department saved");
                        alert.setHeaderText("Department successfully saved!");
                        alert.setContentText(s);
                        alert.showAndWait();
                        log.info("Department saved: {}", s);
                        departmentNameTextField.clear();
                        departmentDescriptionTextField.clear();
                        filterDepartment();
                    });
                });
            }
        }
    }
}
