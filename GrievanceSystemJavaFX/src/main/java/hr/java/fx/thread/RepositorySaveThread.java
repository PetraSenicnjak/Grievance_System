package hr.java.fx.thread;

import hr.java.fx.company.model.Entity;
import hr.java.fx.repository.AbstractRepository;
import hr.java.fx.repository.Database;

/**
 * Thread class for asynchronously saving an entity to a given repository.
 * This class runs in its own thread and performs the save operation using a repository and a database.
 *
 * @param <T> The type of entity being handled, must extend the `Entity` class.
 */
public class RepositorySaveThread<T extends Entity> implements Runnable {
    private final AbstractRepository<T> repository;
    private final T entity;

    /**
     * Constructs a new thread instance for saving an entity.
     *
     * @param repository The repository where the entity will be saved.
     * @param entity The entity to be saved.
     */
    public RepositorySaveThread(AbstractRepository<T> repository, T entity) {
        this.repository = repository;
        this.entity = entity;
    }

    /**
     * Executes the save operation for the provided entity in a separate thread.
     * The method calls the database's `save` method using the provided repository and entity.
     */
    @Override
    public void run() {
        new Database().save(repository, entity);
    }
}
