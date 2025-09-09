package hr.java.fx.company.model;

import java.io.Serializable;
import java.util.List;
import java.util.Objects;

/**
 * Represents a company entity with attributes such as name, address, phone number,
 * employees, and departments.
 * <p>
 * This class extends the {@link Entity} class and implements {@link Serializable},
 * allowing it to be used in persistence mechanisms and serialization processes.
 * </p>
 * <p>
 * A company has relationships to other domain objects, such as {@link Address},
 * {@link Employee}, and {@link Department}.
 * </p>
 *
 */

public class Company extends Entity implements Serializable {

    private String name;
    private Address address;
    private String phone;
    private List<Employee> employees;
    private List<Department> departments;

    public Company(String name, Address address, String phone, List<Employee> employees, List<Department> departments) {
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.employees = employees;
        this.departments = departments;
    }

    public Company(Long id, String name, Address address, String phone, List<Employee> employees,
                   List<Department> departments) {
        super(id);
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.employees = employees;
        this.departments = departments;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public List<Employee> getEmployees() {
        return employees;
    }

    public void setEmployees(List<Employee> employees) {
        this.employees = employees;
    }

    public List<Department> getDepartments() {
        return departments;
    }

    public void setDepartments(List<Department> departments) {
        this.departments = departments;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Company company)) return false;
        if (!super.equals(o)) return false;
        return Objects.equals(name, company.name)
                && Objects.equals(address, company.address)
                && Objects.equals(phone, company.phone)
                && Objects.equals(employees, company.employees)
                && Objects.equals(departments, company.departments);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), name, address, phone, employees, departments);
    }
}
