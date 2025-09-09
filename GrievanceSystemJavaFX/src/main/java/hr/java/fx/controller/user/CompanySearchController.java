package hr.java.fx.controller.user;

import hr.java.fx.company.model.Address;
import hr.java.fx.company.model.Company;
import hr.java.fx.company.model.Department;
import hr.java.fx.company.model.Employee;
import hr.java.fx.controller.utils.DepartmentMethodsHelper;
import hr.java.fx.repository.AddressRepository;
import hr.java.fx.repository.CompanyRepository;
import hr.java.fx.controller.utils.MethodsHelper;
import hr.java.fx.thread.RepositoryFindAllThread;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.*;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * Controller for company search functionality in the application.
 * Manages the initialization and filtering of company data, as well as UI components like tables and combo boxes.
 */

public class CompanySearchController {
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

    /**
     * Initializes UI components and populates data for the company table.
     * Fetches the list of companies asynchronously and updates the combo boxes and table view.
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

        List<Company> companyList = new ArrayList<>();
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
    }

    /**
     * Filters the displayed companies based on user input from combo boxes and list views.
     * Updates the table view with companies matching the selected criteria including name, address,
     * departments, and employees.
     */
    public void filter() {
        Set<Company> companySet = new HashSet<>(companyRepository.findAll());
        ObservableList<Company> companyObservableList = FXCollections.observableArrayList();

        String companyName = companyNameComboBox.getValue();
        if(companyName != null && !companyName.isEmpty()) {
            companySet = companySet.stream()
                    .filter(c -> c.getName().toLowerCase().contains(companyName.toLowerCase()))
                    .collect(Collectors.toSet());
        }

        String restaurantAddress = companyAddressComboBox.getValue();
        if(restaurantAddress!= null && !restaurantAddress.isEmpty()) {
            companySet = companySet.stream()
                    .filter(s -> s.getAddress().getStreet().toLowerCase().contains(restaurantAddress.toLowerCase()))
                    .collect(Collectors.toSet());
        }

        DepartmentMethodsHelper.filterSelectedDepartments(departmentListView, companySet);
        MethodsHelper.filterSelectedEmployees(employeeListView, companySet);

        List<Company> companyList = new ArrayList<>(companySet);
        companyObservableList.setAll(companyList);
        companyTableView.setItems(companyObservableList);
        companyAddressComboBox.getSelectionModel().clearSelection();
        companyNameComboBox.getSelectionModel().clearSelection();
    }
}
