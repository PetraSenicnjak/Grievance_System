package hr.java.fx.thread;

import hr.java.fx.company.model.Entity;
import hr.java.fx.repository.AbstractRepository;
import hr.java.fx.repository.Database;

import java.util.List;

/**
 * Thread class for asynchronously fetching all entities from a given repository and updating the provided list.
 * This class runs in its own thread and synchronizes the updates to ensure safe access to the shared list.
 *
 * @param <T> The type of entities being handled, must extend the `Entity` class.
 */
public class RepositoryFindAllThread<T extends Entity> implements Runnable {
    private final AbstractRepository<T> repository;
    private final List<T> entities;

    /**
     * Constructs a new thread for fetching all entities from a repository.
     *
     * @param repository The repository from which to fetch entities.
     * @param entities The shared list to store the fetched entities.
     */
    public RepositoryFindAllThread(AbstractRepository<T> repository, List<T> entities) {
        this.repository = repository;
        this.entities = entities;
    }

    /**
     * Executes the repository fetch operation in a separate thread.
     * Fetches all entities from the repository, clears the existing list,
     * and adds the fetched entities to the synchronized list.
     */
    @Override
    public void run() {
        List<T> fetchedEntities = new Database().findAll(repository);
        synchronized (entities) {
            entities.clear();
            entities.addAll(fetchedEntities);
        }
    }
}
