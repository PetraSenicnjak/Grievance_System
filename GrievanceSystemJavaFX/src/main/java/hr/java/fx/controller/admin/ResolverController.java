package hr.java.fx.controller.admin;

import hr.java.fx.company.model.Department;
import hr.java.fx.company.model.Resolver;
import hr.java.fx.repository.DepartmentRepository;
import hr.java.fx.repository.ResolverRepository;
import hr.java.fx.thread.RepositoryFindAllThread;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


/**
 * Controller for managing Resolvers within the application.
 * This class handles displaying, filtering, and managing Resolver data,
 * including filtering by departments and searching by first and last name.
 */
public class ResolverController {

    private static final Logger log = LoggerFactory.getLogger(ResolverController.class);

    @FXML
    private TextField resolverFirstNameTextField;
    @FXML
    private TextField resolverLastNameTextField;
    @FXML
    private ListView<CheckBox> departmentListView;
    @FXML
    private TableView<Resolver> resolverTableView;
    @FXML
    private TableColumn<Resolver, String> resolverIdColumn;
    @FXML
    private TableColumn<Resolver, String> resolverFirstNameColumn;
    @FXML
    private TableColumn<Resolver, String> resolverLastNameColumn;
    @FXML
    private TableColumn<Resolver, String> resolverDepartmentColumn;
    @FXML
    private TableColumn<Resolver, String> resolverEmailColumn;
    @FXML
    private TableColumn<Resolver, String> resolverGrievancesColumn;

    private final DepartmentRepository<Department> departmentRepository = new DepartmentRepository<>(Department.class);
    private final ResolverRepository<Resolver> resolverRepository = new ResolverRepository<>(Resolver.class);
    private final Map<String, Long> departmentMap = new HashMap<>();

    /**
     * Initializes the Controller.
     * Binds table columns to Resolver properties, sets up department filter as checkboxes in the ListView,
     * and loads all Resolvers into the TableView.
     */
    public void initialize() {
        resolverIdColumn.setCellValueFactory(celldata ->
                new SimpleStringProperty(celldata.getValue().getId().toString()));
        resolverFirstNameColumn.setCellValueFactory(celldata ->
                new SimpleStringProperty(celldata.getValue().getFirstName()));
        resolverLastNameColumn.setCellValueFactory(celldata ->
                new SimpleStringProperty(celldata.getValue().getLastName()));
        resolverDepartmentColumn.setCellValueFactory(celldata ->
                new SimpleStringProperty(celldata.getValue().getDepartment().getName()));
        resolverEmailColumn.setCellValueFactory(celldata ->
                new SimpleStringProperty(celldata.getValue().getEmail()));
        resolverGrievancesColumn.setCellValueFactory(celldata ->
                new SimpleStringProperty(String.valueOf(celldata.getValue().getGrievances().size())));

        List<Department> departmentList = departmentRepository.findAll();
        departmentList.forEach(department -> {
            departmentMap.put(department.getName(), department.getId());
            CheckBox checkBox = new CheckBox(department.getName());
            departmentListView.getItems().add(checkBox);
        });
        loadResolvers();
    }

    /**
     * Loads all Resolvers from the repository and displays them in the TableView.
     * Utilizes a background thread to retrieve data, followed by updating the UI on the JavaFX Application Thread.
     */
    private void loadResolvers() {
        List<Resolver> resolverList = new ArrayList<>();
        RepositoryFindAllThread<Resolver> thread = new RepositoryFindAllThread<>(resolverRepository, resolverList);
        try(ExecutorService executorService = Executors.newSingleThreadExecutor()) {
            executorService.execute(() -> {
                thread.run();

                Platform.runLater(() -> {
                    ObservableList<Resolver> observableList = FXCollections.observableArrayList(resolverList);
                    resolverTableView.setItems(observableList);

                    List<String> messages = resolverList.stream()
                            .map(r -> r.sendNotification("Grievance received"))
                            .toList();
                    for (String message : messages) {
                        log.info(message);
                    }
                });
            });
        }
    }

    /**
     * Filters the list of Resolvers based on user input.
     * Applies filtering by first name and last name entered the TextFields,
     * as well as department selection from the ListView.
     */
    public void filterResolver() {
        String resolverFirstName = resolverFirstNameTextField.getText().toLowerCase();
        String resolverLastName = resolverLastNameTextField.getText().toLowerCase();

        List<Resolver> resolverList = new ArrayList<>();
        RepositoryFindAllThread<Resolver> thread = new RepositoryFindAllThread<>(resolverRepository, resolverList);
        try(ExecutorService executorService = Executors.newSingleThreadExecutor()) {
            executorService.execute(() -> {
                thread.run();

                Platform.runLater(() -> {

                    List<Resolver> filteredList = resolverList.stream()
                            .filter(r -> (resolverFirstName.isEmpty() || r.getFirstName()
                                            .toLowerCase().contains(resolverFirstName)) &&
                                    (resolverLastName.isEmpty() || r.getLastName()
                                            .toLowerCase().contains(resolverLastName)))
                            .toList();

                    if (resolverFirstName.isEmpty() && resolverLastName.isEmpty()) {
                        filteredList = new ArrayList<>(resolverList);
                    }

                    List<Long> selectedDepartmentIds = departmentListView.getItems().stream()
                            .filter(CheckBox::isSelected)
                            .map(checkBox -> departmentMap.get(checkBox.getText()))
                            .filter(Objects::nonNull)
                            .toList();

                    if (!selectedDepartmentIds.isEmpty()) {
                        filteredList = filteredList.stream()
                                .filter(r -> r.getDepartment() != null && selectedDepartmentIds
                                        .contains(r.getDepartment().getId()))
                                .toList();
                    }

                    ObservableList<Resolver> observableList = FXCollections.observableArrayList(filteredList);
                    resolverTableView.setItems(observableList);
                });
            });
        }
    }
}