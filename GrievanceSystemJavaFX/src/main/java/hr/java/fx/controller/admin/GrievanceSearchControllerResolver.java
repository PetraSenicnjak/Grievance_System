package hr.java.fx.controller.admin;

import hr.java.fx.company.enumeration.Status;
import hr.java.fx.company.model.*;
import hr.java.fx.repository.*;
import hr.java.fx.utils.DeserializationUtils;
import hr.java.fx.utils.SerializationUtils;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Controller responsible for managing the grievance search and operations.
 * This includes filtering grievances based on employee or category, updating grievance statuses,
 * and resolving or closing grievances.
 */
public class GrievanceSearchControllerResolver {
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
    List<Category> categories = categoryRepository.findAll();
    EmployeeRepository<Employee> employeeRepository = new EmployeeRepository<>(Employee.class);
    List<Employee> employees = employeeRepository.findAll();
    GrievanceRepository grievanceRepository = new GrievanceRepository();

    /**
     * Initializes the controller.
     * Sets up the table columns to display grievance data, fills the category and employee ComboBoxes with relevant
     * data, and loads all grievances from the repository into the TableView.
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

        ObservableList<Grievance> grievanceObservableList = FXCollections.observableArrayList(grievanceRepository.findAll());
        grievanceTableView.setItems(grievanceObservableList);

        initializeContextMenu();
    }

    /**
     * Initializes a context menu for the grievance rows that allows users to resolve
     * or close grievances with a right-click action.
     */
    private void initializeContextMenu() {
        ContextMenu contextMenu = new ContextMenu();
        MenuItem editItem = new MenuItem("Resolve");
        editItem.setOnAction(_ -> resolveGrievance());
        contextMenu.getItems().add(editItem);
        MenuItem closeItem = new MenuItem("Close");
        closeItem.setOnAction(_ -> closeGrievance());
        contextMenu.getItems().add(closeItem);

        grievanceTableView.setContextMenu(contextMenu);
        grievanceTableView.setRowFactory(_ -> {
            TableRow<Grievance> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (!row.isEmpty())
                    grievanceTableView.getContextMenu().show(row, event.getScreenX(), event.getScreenY());
            });
            return row;
        });
    }

    /**
     * Filters the grievances displayed in the table based on the selected category,
     * employee, and/or dates (created or resolved).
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
     * Resolves the selected grievance.
     * Updates the grievance's resolved date to the current date and sets the status to "RESOLVED".
     * Changes are logged to the grievance change history using serialization.
     */
    public void resolveGrievance() {
        List<Grievance> grievances = grievanceRepository.findAll();
        Grievance grievance = grievanceTableView.getSelectionModel().getSelectedItem();
        if(grievance != null && (grievance.getStatus() == Status.IN_PROGRESS || grievance.getStatus() == Status.OPEN)) {
            for(Grievance g : grievances) {
                if(g.getId().equals(grievance.getId())) {
                    List<GrievanceChange> grievanceChangeList = DeserializationUtils.deserializeGrievanceChanges();
                    if(grievanceChangeList == null || grievanceChangeList.isEmpty()) {
                        grievanceChangeList = new ArrayList<>();
                    }
                    GrievanceChange grievanceChange = new GrievanceChange();
                    grievanceChange.setOldGrievance(grievance);

                    g.setResolvedDate(LocalDate.now());
                    g.setStatus(Status.RESOLVED);
                    grievanceRepository.update(g);
                    ResolverRepository<Resolver> resolversRepository = new ResolverRepository<>(Resolver.class);
                    List<Resolver> resolvers = resolversRepository.findAll();
                    Collections.shuffle(resolvers);
                    Resolver resolver = resolvers.getFirst();
                    resolversRepository.addNewGrievance(resolver, grievance);

                    grievanceChange.setNewGrievance(g);
                    grievanceChange.setRole(User.INSTANCE.getValue());
                    grievanceChangeList.add(grievanceChange);
                    SerializationUtils.serializeGrievanceChanges(grievanceChangeList);
                }
            }
        }
        else {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText("Grievance could not be resolved!");
            alert.showAndWait();
        }
        ObservableList<Grievance> grievanceObservableList = FXCollections.observableArrayList(grievanceRepository.findAll());
        grievanceTableView.setItems(grievanceObservableList);
        categoryComboBox.getSelectionModel().clearSelection();
        employeeComboBox.getSelectionModel().clearSelection();
    }

    /**
     * Closes the selected grievance.
     * Updates the grievance's resolved date to the current date and sets the status to "CLOSED".
     * Changes are logged to the grievance change history using serialization.
     */
    public void closeGrievance() {
        List<Grievance> grievances = grievanceRepository.findAll();
        Grievance grievance = grievanceTableView.getSelectionModel().getSelectedItem();
        if(grievance != null && grievance.getStatus() == Status.RESOLVED) {
            for(Grievance g : grievances) {
                if(g.getId().equals(grievance.getId())) {
                    List<GrievanceChange> grievanceChangeList = DeserializationUtils.deserializeGrievanceChanges();
                    if(grievanceChangeList == null || grievanceChangeList.isEmpty()) {
                        grievanceChangeList = new ArrayList<>();
                    }
                    GrievanceChange grievanceChange = new GrievanceChange();

                    grievanceChange.setOldGrievance(grievance);
                    g.setResolvedDate(LocalDate.now());
                    g.setStatus(Status.CLOSED);
                    grievanceRepository.update(g);
                    ResolverRepository<Resolver> resolversRepository = new ResolverRepository<>(Resolver.class);
                    List<Resolver> resolvers = resolversRepository.findAll();
                    Collections.shuffle(resolvers);
                    Resolver resolver = resolvers.getFirst();
                    resolversRepository.addNewGrievance(resolver, grievance);

                    grievanceChange.setNewGrievance(g);
                    grievanceChange.setRole(User.INSTANCE.getValue());
                    grievanceChangeList.add(grievanceChange);
                    SerializationUtils.serializeGrievanceChanges(grievanceChangeList);
                }
            }
        }
        else {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText("Grievance could not be closed!");
            alert.showAndWait();
        }
        ObservableList<Grievance> grievanceObservableList = FXCollections.observableArrayList(grievanceRepository.findAll());
        grievanceTableView.setItems(grievanceObservableList);
    }
}
