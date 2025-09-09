package hr.java.fx.company.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Represents an abstract base class for all persons in the system.
 * <p>
 * This class extends {@link Entity} and implements {@link Serializable}, providing
 * a common structure for entities that represent persons. It includes fields
 * for a first name and a last name, along with their respective getter and setter methods.
 * </p>
 *
 * <p>
 * The {@code Person} class is designed to serve as a base class for more specific
 * person-related entities, such as employees or customers, within the system's domain model.
 * It provides constructors for different use cases, including one that associates
 * an ID with the person.
 * </p>
 *
 */

public abstract class Person extends Entity implements Serializable {
    private String firstName;
    private String lastName;

    protected Person() {
    }

    protected Person(String firstName, String lastName) {
        this.firstName = firstName;
        this.lastName = lastName;
    }

    protected Person(Long id, String firstName, String lastName) {
        super(id);
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Person person)) return false;
        if (!super.equals(o)) return false;
        return Objects.equals(firstName, person.firstName) && Objects.equals(lastName, person.lastName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), firstName, lastName);
    }
}
