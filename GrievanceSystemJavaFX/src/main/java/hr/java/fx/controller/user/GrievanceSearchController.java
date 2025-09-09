package hr.java.fx.controller.user;

import hr.java.fx.company.enumeration.Status;
import hr.java.fx.company.model.Category;
import hr.java.fx.company.model.Employee;
import hr.java.fx.company.model.Grievance;
import hr.java.fx.controller.utils.MethodsHelper;
import hr.java.fx.repository.CategoryRepository;
import hr.java.fx.repository.EmployeeRepository;
import hr.java.fx.repository.GrievanceRepository;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Controller for searching and managing grievances within the application.
 * Handles filtering based on grievance details, initializes data for categories, employees, and grievances,
 * and manages context menus.
 */
public class GrievanceSearchController {

    @FXML
    private ComboBox<String> categoryComboBox;
    @FXML
    private ComboBox<String> employeeComboBox;
    @FXML
    private DatePicker createdDatePicker;
    @FXML
    private DatePicker resolvedDatePicker;
    @FXML
    private TableView<Grievance> grievanceTableView;
    @FXML
    private TableColumn<Grievance, String> grievanceIdColumn;
    @FXML
    private TableColumn<Grievance, String> grievanceEmployeeColumn;
    @FXML
    private TableColumn<Grievance, String> grievanceCategoryColumn;
    @FXML
    private TableColumn<Grievance, String> grievanceDescriptionColumn;
    @FXML
    private TableColumn<Grievance, String> grievanceCreatedDateColumn;
    @FXML
    private TableColumn<Grievance, String> grievanceResolvedDateColumn;
    @FXML
    private TableColumn<Grievance, String> grievanceStatusColumn;

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy.");
    CategoryRepository<Category> categoryRepository = new CategoryRepository<>(Category.class);
    List<Category> categories = new ArrayList<>(categoryRepository.findAll());
    EmployeeRepository<Employee> employeeRepository = new EmployeeRepository<>(Employee.class);
    List<Employee> employees = new ArrayList<>(employeeRepository.findAll());
    GrievanceRepository grievanceRepository = new GrievanceRepository();

    /**
     * Initializes the UI components and loads grievance data into the table view.
     * Sets up column mappings, populates category and employee combo boxes, and adds context menu functionality.
     */
    public void initialize() {
        categoryComboBox.getItems().setAll(categories.stream().map(Category::getName).toList());

        employeeComboBox.getItems().setAll(employees.stream().map(Employee::getFirstName).toList());

        grievanceIdColumn.setCellValueFactory(celldata ->
                new SimpleStringProperty(String.valueOf(celldata.getValue().getId())));

        grievanceEmployeeColumn.setCellValueFactory(celldata ->
                new SimpleStringProperty(celldata.getValue().getEmployee().getFirstName()));

        grievanceCategoryColumn.setCellValueFactory(celldata ->
                new SimpleStringProperty(celldata.getValue().getCategory().getName()));

        grievanceDescriptionColumn.setCellValueFactory(celldata ->
                new SimpleStringProperty(celldata.getValue().getDescription()));

        grievanceCreatedDateColumn.setCellValueFactory(celldata ->
                new SimpleStringProperty(celldata.getValue().getCreatedDate().format(formatter)));

        grievanceResolvedDateColumn.setCellValueFactory(celldata -> {
            LocalDate resolvedDate = celldata.getValue().getResolvedDate();
            String formattedDate = (resolvedDate.equals(LocalDate.EPOCH)) ? "-" : resolvedDate.format(formatter);
            return new SimpleStringProperty(formattedDate);
        });

        grievanceStatusColumn.setCellValueFactory(celldata ->
                new SimpleStringProperty(celldata.getValue().getStatus().toString()));

        ObservableList<Grievance> grievanceObservableList = FXCollections
                .observableArrayList(grievanceRepository.findAll());
        grievanceTableView.setItems(grievanceObservableList);
        initializeContextMenu();
    }

    /**
     * Filters grievances in the table view based on criteria like category, employee, creation date, and resolution date.
     * Updates the table view with grievances that match the selected filters.
     */
    public void filterGrievances() {
        ObservableList<Grievance> grievanceObservableList = FXCollections
                .observableArrayList(grievanceRepository.findAll());
        Set<Grievance> grievanceSet = new HashSet<>(grievanceObservableList);

        String categoryName = categoryComboBox.getValue();
        if (categoryName != null) {
            grievanceSet = grievanceSet.stream()
                    .filter(g->g.getCategory().getName().equalsIgnoreCase(categoryName))
                    .collect(Collectors.toSet());
        }

        String employeeName = employeeComboBox.getValue();
        if (employeeName != null) {
            grievanceSet = grievanceSet.stream()
                    .filter(g->g.getEmployee().getFirstName().equalsIgnoreCase(employeeName))
                    .collect(Collectors.toSet());
        }

        LocalDate createdDate = createdDatePicker.getValue();
        if (createdDate != null) {
            grievanceSet = grievanceSet.stream()
                    .filter(g -> g.getCreatedDate().equals(createdDate))
                    .collect(Collectors.toSet());
        }

        LocalDate resolvedDate = resolvedDatePicker.getValue();
        if(resolvedDate != null) {
            grievanceSet = grievanceSet.stream()
                    .filter(g -> g.getResolvedDate().equals(resolvedDate))
                    .collect(Collectors.toSet());
        }

        grievanceObservableList.clear();
        grievanceObservableList.addAll(grievanceSet);
        grievanceTableView.setItems(grievanceObservableList);
        categoryComboBox.getSelectionModel().clearSelection();
        employeeComboBox.getSelectionModel().clearSelection();
    }

    /**
     * Initializes the context menu for grievances listed in the table view.
     * Adds a "More info" option for grievances with a status of "Resolved" or "Closed" to provide additional details.
     */
    private void initializeContextMenu() {
        ContextMenu contextMenu = new ContextMenu();

        grievanceTableView.getSelectionModel().selectedItemProperty()
                .addListener((_, _, newValue) -> {
            contextMenu.getItems().clear();
            if (newValue != null) {
                Status status = newValue.getStatus();
                if (status != null && (status.equals(Status.RESOLVED) || status.equals(Status.CLOSED))) {
                    MenuItem menuItem = new MenuItem("More info");
                    menuItem.setOnAction(_ -> {
                        Alert alert = new Alert(Alert.AlertType.INFORMATION);
                        alert.setTitle("More info");
                        alert.setHeaderText("More information");
                        alert.setContentText(MethodsHelper.findMoreInfo(newValue).toString());
                        alert.showAndWait();
                    });
                    contextMenu.getItems().add(menuItem);
                }
            }
        });

        grievanceTableView.setRowFactory(_ -> {
            TableRow<Grievance> row = new TableRow<>();
            row.setContextMenu(contextMenu);
            return row;
        });
    }
}
