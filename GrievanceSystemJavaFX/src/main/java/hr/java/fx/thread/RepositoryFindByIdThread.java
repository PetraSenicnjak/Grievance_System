package hr.java.fx.thread;

import hr.java.fx.company.model.Entity;
import hr.java.fx.repository.AbstractRepository;
import hr.java.fx.repository.Database;

/**
 * Thread class for asynchronously fetching a single entity by its ID from a given repository.
 * This class runs in its own thread and performs the lookup operation using a repository and database.
 *
 * @param <T> The type of entity being handled, must extend the `Entity` class.
 */
public class RepositoryFindByIdThread<T extends Entity> implements Runnable {
    private final AbstractRepository<T> repository;
    private final Long id;

    /**
     * Constructs a new thread instance for fetching an entity by its ID.
     *
     * @param repository The repository to fetch the entity from.
     * @param id The ID of the entity to be fetched.
     */
    public RepositoryFindByIdThread(AbstractRepository<T> repository, Long id) {
        this.repository = repository;
        this.id = id;
    }

    /**
     * Executes the repository fetch operation for the specified entity ID in a separate thread.
     * The method calls the database's `findById` method using the provided repository and ID.
     */
    @Override
    public void run() {
        new Database().findById(id, repository);
    }
}
