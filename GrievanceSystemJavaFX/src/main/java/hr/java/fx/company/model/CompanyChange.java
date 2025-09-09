package hr.java.fx.company.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.stream.Collectors;

/**
 * Represents a record of changes made to a {@link Company}.
 * <p>
 * This class encapsulates information about the previous state of a company
 * ({@code oldCompany}), the new state ({@code newCompany}), the role responsible
 * for the change, and the time when the change occurred.
 * </p>
 * <p>
 * Useful for tracking modifications and maintaining a history of changes
 * in the system.
 * </p>
 *
 */

public class CompanyChange implements Serializable {
    private Company oldCompany;
    private Company newCompany;
    private String role;
    private LocalDateTime dateTime;

    public CompanyChange() {
        this.dateTime = LocalDateTime.now();
    }

    public CompanyChange(Company oldCompany, Company newCompany, String role, LocalDateTime dateTime) {
        this.oldCompany = oldCompany;
        this.newCompany = newCompany;
        this.role = role;
        this.dateTime = dateTime;
    }

    public String oldValueToString() {
        String name = this.oldCompany.getName();
        String address = this.oldCompany.getAddress().getStreet();
        String phone = this.oldCompany.getPhone();
        String departments = this.oldCompany.getDepartments().stream()
                .map(Department::getName)
                .collect(Collectors.joining(","));
        String employees  = this.oldCompany.getEmployees().stream()
                .map(Employee::getFirstName)
                .collect(Collectors.joining(","));
        return "Company:\n Name: " + name
                + "\nAddress: " + address
                + "\nPhone: " + phone
                + "\nDepartments: " + departments
                + "\nEmployees: " + employees;
    }

    public String newValueToString() {
        String name = this.newCompany.getName();
        String address = this.newCompany.getAddress().getStreet();
        String phone = this.newCompany.getPhone();
        String departments = this.newCompany.getDepartments().stream()
                .map(Department::getName)
                .collect(Collectors.joining(","));
        String employees  = this.newCompany.getEmployees().stream()
                .map(Employee::getFirstName)
                .collect(Collectors.joining(","));
        return "Company:\n Name: " + name
                + "\nAddress: " + address
                + "\nPhone: " + phone
                + "\nDepartments: " + departments
                + "\nEmployees: " + employees;
    }

    public Company getOldCompany() {
        return oldCompany;
    }

    public void setOldCompany(Company oldCompany) {
        this.oldCompany = oldCompany;
    }

    public Company getNewCompany() {
        return newCompany;
    }

    public void setNewCompany(Company newCompany) {
        this.newCompany = newCompany;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }
}
