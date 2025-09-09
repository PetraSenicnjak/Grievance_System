package hr.java.fx.company.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Represents a department within a company.
 * <p>
 * This class includes information such as the department's name and description.
 * It extends the {@link Entity} class and implements {@link Serializable},
 * making it suitable for persistence and serialization.
 * </p>
 *
 * <p>
 * Departments can be used to categorize and organize different areas of a company.
 * </p>
 *
 */

public class Department extends Entity implements Serializable {

    private String name;
    private String description;

    public Department(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public Department(Long id, String name, String description) {
        super(id);
        this.name = name;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Department that)) return false;
        if (!super.equals(o)) return false;
        return Objects.equals(name, that.name) && Objects.equals(description, that.description);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), name, description);
    }
}
