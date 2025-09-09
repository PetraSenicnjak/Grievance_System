package hr.java.fx.repository;

import hr.java.fx.company.exeption.RepositoryAccessExeption;
import hr.java.fx.company.model.Entity;
import hr.java.fx.thread.ExecutorServiceManager;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

/**
 * Class responsible for managing connections with the database and providing
 * thread-safe operations for data access through repository objects.
 * Utilizes an `ExecutorServiceManager` for asynchronous database connection tasks.
 */
public class Database {
    private static boolean activeConnectionWithDatabase = false;
    private static final ExecutorServiceManager executorServiceManager = ExecutorServiceManager.getInstance();

    /**
     * Establishes a new database connection using properties stored in the `database.properties` file.
     * The connection is created using a separate thread via the `ExecutorServiceManager`.
     *
     * @return              A valid `Connection` object for interacting with the database.
     * @throws SQLException If the connection cannot be established or if an error occurs during load.
     */
    public static synchronized  Connection connectionToDatabase() throws SQLException {
        Callable<Connection> connectionTask = () -> {
            Properties props = new Properties();
            try (var inputStream = Database.class.getClassLoader().getResourceAsStream("database.properties")) {
                if (inputStream == null) {
                    throw new IOException("Database properties file not found in resources");
                }
                props.load(inputStream);
            }
            return DriverManager.getConnection(
                    props.getProperty("databaseUrl"),
                    props.getProperty("username"),
                    props.getProperty("password"));
        };

        try {
            Future<Connection> futureConnection = executorServiceManager.submitTask(connectionTask);
            return futureConnection.get();
        } catch (InterruptedException | ExecutionException e) {
            Thread.currentThread().interrupt();
            throw new SQLException("Failed to establish database connection", e);
        }
    }

    /**
     * Closes the specified database connection.
     *
     * @param  connection   The `Connection` object to close. Can be `null`.
     * @throws SQLException If an error occurs while closing the connection.
     */
    public void disconnectFromDatabase(Connection connection) throws SQLException {
        if (connection != null) {
            connection.close();
        }
    }

    /**
     * Saves an entity to the database using the provided repository.
     * This method ensures thread-safe access to the database by synchronizing access.
     *
     * @param  <T>                      The type of the entity being saved.
     * @param  repository               The repository object used to save the entity.
     * @param  object                   The entity to save to the database.
     * @throws RepositoryAccessExeption If the thread is interrupted while attempting to save the entity.
     */
    public synchronized <T extends Entity> void save(AbstractRepository<T> repository, T object) {
        while (activeConnectionWithDatabase) {
            try {
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RepositoryAccessExeption("Thread interrupted while waiting to save entity.", e);
            }
        }
        activeConnectionWithDatabase = true;
        repository.save(object);
        activeConnectionWithDatabase = false;
        notifyAll();
    }

    /**
     * Retrieves all entities from the database using the provided repository.
     * This method ensures thread-safe access to the database by synchronizing access.
     *
     * @param  <T>                      The type of entities being retrieved.
     * @param  repository               The repository object used to retrieve entities.
     * @return                          A list of all entities retrieved from the database.
     * @throws RepositoryAccessExeption If the thread is interrupted while attempting to retrieve the entities.
     */
    public synchronized <T extends Entity> List<T> findAll(AbstractRepository<T> repository) {
        while (activeConnectionWithDatabase) {
            try {
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RepositoryAccessExeption("Thread interrupted while waiting to find entities.", e);
            }
        }
        activeConnectionWithDatabase = true;
        List<T> list = repository.findAll();
        activeConnectionWithDatabase = false;
        notifyAll();
        return list;
    }

    /**
     * Finds an entity from the database by its ID using the provided repository.
     * This method ensures thread-safe access to the database by synchronizing access.
     *
     * @param  <T>                      The type of the entity being retrieved.
     * @param  id                       The unique ID of the entity to retrieve.
     * @param  repository               The repository object used to retrieve the entity.
     * @return                          The entity with the specified ID.
     * @throws RepositoryAccessExeption If the thread is interrupted while attempting to retrieve the entity.
     */
    public synchronized <T extends Entity> T findById(Long id, AbstractRepository<T> repository) {
        while (activeConnectionWithDatabase) {
            try {
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RepositoryAccessExeption("Thread interrupted while waiting to find entity.", e);
            }
        }
        activeConnectionWithDatabase = true;

        T entity = repository.findById(id);
        activeConnectionWithDatabase = false;
        notifyAll();
        return entity;
    }
}
