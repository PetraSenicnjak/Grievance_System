package hr.java.fx.controller.admin;

import hr.java.fx.company.exeption.RepositoryAccessExeption;
import hr.java.fx.company.model.*;
import hr.java.fx.controller.utils.DepartmentMethodsHelper;
import hr.java.fx.controller.utils.EditCompanyUtils;
import hr.java.fx.controller.utils.MethodsHelper;
import hr.java.fx.repository.AddressRepository;
import hr.java.fx.repository.CompanyRepository;
import hr.java.fx.thread.RepositoryFindAllThread;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * Controller class responsible for displaying, filtering, editing, and deleting companies.
 * Provides a graphical user interface (GUI) for managing companies and their details.
 */
public class CompanyController {
    private static final Logger log = LoggerFactory.getLogger(CompanyController.class);

    @FXML
    private ComboBox<String> companyNameComboBox;
    @FXML
    private ComboBox<String> companyAddressComboBox;
    @FXML
    private ListView<CheckBox> departmentListView;
    @FXML
    private ListView<CheckBox> employeeListView;
    @FXML
    private TableView<Company> companyTableView;
    @FXML
    private TableColumn<Company, String> companyIdColumn;
    @FXML
    private TableColumn<Company, String> companyNameColumn;
    @FXML
    private TableColumn<Company, String> companyAddressColumn;
    @FXML
    private TableColumn<Company, String> companyPhoneColumn;
    @FXML
    private TableColumn<Company, String> companyDepartmentsColumn;
    @FXML
    private TableColumn<Company, String> companyEmployeesColumn;

    CompanyRepository<Company> companyRepository = new CompanyRepository<>(Company.class);
    AddressRepository<Address> addressRepository = new AddressRepository<>(Address.class);
    List<Company> companyList = new ArrayList<>();

    /**
     * Initializes the controller.
     * Sets up table columns, fills ComboBoxes, populates the table with company data,
     * and sets up event listeners for context menus.
     */
    public void initialize() {
        companyIdColumn.setCellValueFactory(celldata ->
                new SimpleStringProperty(celldata.getValue().getId().toString()));

        companyNameColumn.setCellValueFactory(celldata ->
                new SimpleStringProperty(celldata.getValue().getName()));

        companyAddressColumn.setCellValueFactory(celldata ->
                new SimpleStringProperty(celldata.getValue().getAddress().getStreet()));

        companyPhoneColumn.setCellValueFactory(celldata ->
                new SimpleStringProperty(celldata.getValue().getPhone()));

        companyDepartmentsColumn.setCellValueFactory(celldata ->
                new SimpleStringProperty(celldata.getValue().getDepartments().stream()
                        .map(Department::getName)
                        .collect(Collectors.joining(", "))));

        companyEmployeesColumn.setCellValueFactory(celldata ->
                new SimpleStringProperty(celldata.getValue().getEmployees().stream()
                        .map(Employee::getFirstName)
                        .collect(Collectors.joining(", "))));

        DepartmentMethodsHelper.showDepartmentsInListView(departmentListView);
        MethodsHelper.showEmployeeInListView(employeeListView);

        RepositoryFindAllThread<Company> thread = new RepositoryFindAllThread<>(companyRepository, companyList);
        try(ExecutorService executor = Executors.newSingleThreadExecutor()) {
            executor.execute(() -> {
                thread.run();
                Platform.runLater(() -> {
                    Set<Company> companySet = new HashSet<>(companyList);
                    companyNameComboBox.getItems().addAll(companySet.stream()
                            .map(Company::getName)
                            .toList());

                    companyAddressComboBox.getItems().addAll(addressRepository.findAll().stream()
                            .map(Address::getStreet)
                            .distinct()
                            .toList());

                    ObservableList<Company> companyObservableList = FXCollections.observableList(companyList);
                    companyTableView.setItems(companyObservableList);
                });
            });
        }
        showContextMenu();
    }


    /**
     * Filters the companies based on the entered criteria.
     * Criteria include company name, address, selected departments, and employees.
     */
    public void filter() {
        RepositoryFindAllThread<Company> thread2 = new RepositoryFindAllThread<>(companyRepository, companyList);
        try(ExecutorService executor = Executors.newSingleThreadExecutor()) {
            executor.execute(() -> {
                thread2.run();
                Platform.runLater(() -> {

                    Set<Company> companySet = new HashSet<>(companyList);
                    String companyName = companyNameComboBox.getValue();
                    if (companyName != null && !companyName.isEmpty()) {
                        companySet = companySet.stream()
                                .filter(c -> c.getName().toLowerCase().contains(companyName.toLowerCase()))
                                .collect(Collectors.toSet());
                    }
                    String companyAddress = companyAddressComboBox.getValue();
                    if (companyAddress != null && !companyAddress.isEmpty()) {
                        companySet = companySet.stream()
                                .filter(s -> s.getAddress().getStreet().toLowerCase()
                                        .contains(companyAddress.toLowerCase()))
                                .collect(Collectors.toSet());
                    }

                    DepartmentMethodsHelper.filterSelectedDepartments(departmentListView, companySet);
                    MethodsHelper.filterSelectedEmployees(employeeListView, companySet);
                    List<Company> filteredList = new ArrayList<>(companySet);
                    ObservableList<Company> companyObservableList = FXCollections.observableList(filteredList);
                    companyTableView.setItems(companyObservableList);
                    companyAddressComboBox.getSelectionModel().clearSelection();
                    companyNameComboBox.getSelectionModel().clearSelection();
                });
            });
        }
    }

    /**
     * Deletes the selected company from the repository.
     * Removes the selected company from the table after confirmation.
     *
     * @throws RepositoryAccessExeption if an error occurs while accessing the database.
     * @throws SQLException             if there's a SQL error during the operation.
     */
    private void deleteCompany() throws RepositoryAccessExeption, SQLException {
        Company company = companyTableView.getSelectionModel().getSelectedItem();
        if (company != null) {

            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Delete Company");
            alert.setHeaderText("Delete Company");
            alert.setContentText("Are you sure you want to delete this company?");
            alert.getButtonTypes().setAll(ButtonType.YES, ButtonType.NO);
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.YES) {
                companyRepository.delete(company);
                filter();
                log.info("Company deleted");
            }
        }
    }

    /**
     * Configures and displays the context menu with "Edit" and "Delete" options.
     * Allows the user to interact with the companies listed in the table.
     */
    private void showContextMenu() {
        ContextMenu contextMenu = new ContextMenu();
        MenuItem editItem = new MenuItem("Edit");
        editItem.setOnAction(_ -> EditCompanyUtils.editCompany(companyTableView,
                addressRepository.findAll(), log));
        contextMenu.getItems().add(editItem);

        MenuItem deleteItem = new MenuItem("Delete");
        deleteItem.setOnAction(_ -> {
            try {
                deleteCompany();
            } catch (SQLException e) {
                throw new RepositoryAccessExeption(e);
            }
        });
        contextMenu.getItems().add(deleteItem);

        companyTableView.setContextMenu(contextMenu);
        companyTableView.setRowFactory(_ -> {
            TableRow<Company> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (!row.isEmpty()) {
                    contextMenu.show(row, event.getScreenX(), event.getScreenY());
                }
            });
            return row;
        });
    }
}