package hr.java.fx.company.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Represents an employee within a company.
 * <p>
 * This class extends the {@link Person} class and implements {@link Serializable},
 * including additional details such as the department the employee belongs to,
 * their email address, and the path to their profile image.
 * </p>
 * <p>
 * Employees are associated with {@link Department}, enabling organizational structure
 * within a company.
 * </p>
 *
 */

public class Employee extends Person implements Serializable {

    private Department department;
    private String email;
    private String imagePath;

    public Employee(Long id, String firstName, String lastName, Department department, String email, String imagePath) {
        super(id, firstName, lastName);
        this.department = department;
        this.email = email;
        this.imagePath = imagePath;
    }

    public Employee(String firstName, String lastName, Department department, String email, String imagePath) {
        super(firstName, lastName);
        this.department = department;
        this.email = email;
        this.imagePath = imagePath;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Employee employee)) return false;
        if (!super.equals(o)) return false;
        return Objects.equals(department, employee.department)
                && Objects.equals(email, employee.email)
                && Objects.equals(imagePath, employee.imagePath);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), department, email, imagePath);
    }
}
