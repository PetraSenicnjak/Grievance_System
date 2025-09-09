package hr.java.fx.repository;

import hr.java.fx.company.model.Entity;

import java.util.List;

/**
 * Abstract base class for repositories managing entities of type `T`.
 * Provides a foundation for repository operations such as finding, retrieving all, and saving entities.
 * Classes inheriting this abstract class must implement its methods to handle specific entity types.
 *
 * @param <T> The type of entity this repository manages, extending the `Entity` base class.
 */
public abstract class AbstractRepository<T extends Entity> {
    /**
     * Finds an entity by its unique identifier.
     *
     * @param id The unique identifier of the entity to find.
     * @return The entity with the given ID, or null if no such entity exists.
     */
    abstract T findById(Long id);

    /**
     * Retrieves all entities managed by this repository.
     *
     * @return A list of all entities.
     */
    abstract List<T> findAll();

    /**
     * Persists the given entity to the repository.
     *
     * @param entity The entity to save.
     */
    abstract void save(T entity);
}
