package hr.java.fx.controller.utils;

import hr.java.fx.company.model.Company;
import hr.java.fx.company.model.Department;
import hr.java.fx.company.model.Employee;
import hr.java.fx.repository.DepartmentRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListView;

import java.util.*;
import java.util.stream.Collectors;

public class DepartmentMethodsHelper {

    static DepartmentRepository<Department> departmentRepository = new DepartmentRepository<>(Department.class);
    static Map<String, Long> departmentMap = new HashMap<>();
    static List<Department> departmentList = new ArrayList<>(departmentRepository.findAll());


    /**
     * Creates a department dropdown menu for selecting an associated department.
     *
     * @param employee  The {@link Employee} whose department will be initially selected.
     * @return          A {@link ComboBox} populated with department names.
     */
    public static ComboBox<String> createDepartmentComboBox(Employee employee) {
        ObservableList<String> observableListDepartment = FXCollections.observableArrayList(
                departmentList.stream().map(Department::getName).toList());
        ComboBox<String> departmentComboBoxEdit = new ComboBox<>(observableListDepartment);
        departmentComboBoxEdit.setValue(employee.getDepartment().getName());
        return departmentComboBoxEdit;
    }

    /**
     * Filters a set of {@link Company} entities based on the selected departments in a ListView.
     *
     * @param departmentListView The {@link ListView} containing checkboxes for department selection.
     * @param companySet         The original set of companies to filter. The filtered results will replace this set.
     */
    public static void filterSelectedDepartments(ListView<CheckBox> departmentListView, Set<Company> companySet) {
        Set<Long> selectedDepartmentIds = departmentListView.getItems().stream()
                .filter(CheckBox::isSelected)
                .map(checkBox -> departmentMap.get(checkBox.getText()))
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        if (!selectedDepartmentIds.isEmpty()) {
            Set<Company> filteredCompanies = companySet.stream()
                    .filter(company -> company.getDepartments().stream()
                            .anyMatch(dep -> selectedDepartmentIds.contains(dep.getId())))
                    .collect(Collectors.toSet());

            companySet.clear();
            companySet.addAll(filteredCompanies);
        }
    }

    /**
     * Populates a {@link ListView} with the available {@link Department} entities as checkboxes.
     * Stores the department names and their IDs in an internal map for easier filtering.
     *
     * @param departmentListView The {@link ListView} to populate with department checkboxes.
     */
    public static void showDepartmentsInListView(ListView<CheckBox> departmentListView) {
        List<Department> departmentList = departmentRepository.findAll();
        for(Department department : departmentList) {
            departmentMap.put(department.getName(), department.getId());
            CheckBox checkBox = new CheckBox(department.getName());
            departmentListView.getItems().add(checkBox);
        }
    }

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private DepartmentMethodsHelper() {}
}
