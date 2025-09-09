package hr.java.fx.company.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Represents a category model with name and description, used to organize and classify entities.
 * <p>
 * This class extends the {@link Entity} class and implements {@link Serializable},
 * allowing it to be persisted and serialized.
 * </p>
 * <p>
 * A category may optionally include an identifier inherited from the {@link Entity} superclass.
 * </p>
 *
 */

public class Category extends Entity implements Serializable {

    private String name;
    private String description;

    public Category(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public Category(Long id, String name, String description) {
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
        if (!(o instanceof Category category)) return false;
        if (!super.equals(o)) return false;
        return Objects.equals(name, category.name) && Objects.equals(description, category.description);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), name, description);
    }
}
