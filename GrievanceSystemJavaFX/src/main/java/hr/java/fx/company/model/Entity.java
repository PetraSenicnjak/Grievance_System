package hr.java.fx.company.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Represents a base abstract class for entities in the system.
 * <p>
 * This class provides a unique identifier {@code id} which is used as a common
 * property for all entities extending this class. It also implements {@link Serializable},
 * enabling instances of its subclasses to be serialized.
 * </p>
 *
 * <p>
 * The {@code Entity} class is designed to be extended by domain-specific classes
 * such as {@code Company}, {@code Department}, and others within the system.
 * </p>
 *
 */

public abstract class Entity implements Serializable {

    private Long id;

    protected Entity() {}

    protected Entity(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Entity entity)) return false;
        return Objects.equals(id, entity.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
