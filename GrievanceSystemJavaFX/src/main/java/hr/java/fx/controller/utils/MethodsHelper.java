package hr.java.fx.controller.utils;

import hr.java.fx.company.generic.GrievanceResolutionGeneric;
import hr.java.fx.company.model.*;
import hr.java.fx.repository.*;

import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.File;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Utility class providing reusable methods to assist with common operations across the application.
 * Includes methods for filtering, initializing views, handling dialogs, and editing entities.
 * <p>
 * This class is designed for static usage and cannot be instantiated.
 */
public class MethodsHelper {

    static EmployeeRepository<Employee> employeeRepository = new EmployeeRepository<>(Employee.class);
    static AddressRepository<Address> addressRepository = new AddressRepository<>(Address.class);
    static CompanyRepository<Company> companyRepository = new CompanyRepository<>(Company.class);
    static Map<String, Long> employeeMap = new HashMap<>();


    /**
     * Populates a {@link ListView} with the available {@link Employee} entities as checkboxes.
     * Stores the employee names and their IDs in an internal map for easier filtering.
     *
     * @param employeeListView The {@link ListView} to populate with employee checkboxes.
     */
    public static void showEmployeeInListView(ListView<CheckBox> employeeListView) {
        List<Employee> employeeList = employeeRepository.findAll();
        for(Employee employee : employeeList) {
            employeeMap.put(employee.getFirstName(), employee.getId());
            CheckBox checkBox = new CheckBox(employee.getFirstName());
            employeeListView.getItems().add(checkBox);
        }
    }

    /**
     * Filters a set of {@link Company} entities based on the selected employees in a ListView.
     *
     * @param employeeListView The {@link ListView} containing checkboxes for employee selection.
     * @param companySet       The original set of companies to filter. The filtered results will replace this set.
     */
    public static void filterSelectedEmployees(ListView<CheckBox> employeeListView, Set<Company> companySet) {
        Set<Long> selectedEmployeeIds = employeeListView.getItems().stream()
                .filter(CheckBox::isSelected)
                .map(checkBox -> employeeMap.get(checkBox.getText()))
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        if (!selectedEmployeeIds.isEmpty()) {
            Set<Company> filteredCompanies = companySet.stream()
                    .filter(company -> company.getEmployees().stream()
                            .anyMatch(emp -> selectedEmployeeIds.contains(emp.getId())))
                    .collect(Collectors.toSet());

            companySet.clear();
            companySet.addAll(filteredCompanies);
        }
    }

    /**
     * Initializes an image column in a table to display associated {@link Employee} pictures.
     *
     * @param employeeTableView The {@link TableView} containing employees.
     * @param image             The {@link TableColumn} that should display images.
     */
    public static void initializeImageColumn(TableView<Employee> employeeTableView, TableColumn<Employee,
            ImageView> image) {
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
    }

    /**
     * Retrieves detailed information about a specific grievance's associated resolver.
     *
     * @param  g The {@link Grievance} to retrieve information for.
     * @return A {@link GrievanceResolutionGeneric} containing the resolver and resolution message.
     */
    public static GrievanceResolutionGeneric<Resolver, String> findMoreInfo(Grievance g) {
        ResolverRepository<Resolver> resolverRepository = new ResolverRepository<>(Resolver.class);
        List<Resolver> resolverList = resolverRepository.findAll();

        Resolver resolver = resolverList.stream()
                .filter(r -> r.getGrievances().contains(g))
                .findFirst()
                .orElseGet(Resolver::new);

        return new GrievanceResolutionGeneric<>(resolver, "Resolution of your grievance has been completed.\n" +
                "We hope this resolves the issue to your satisfaction.");
    }


    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private MethodsHelper() {}
}
