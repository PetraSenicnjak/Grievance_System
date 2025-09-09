package hr.java.fx.repository;

import hr.java.fx.company.exeption.EmptyRepositoryExeption;
import hr.java.fx.company.exeption.RepositoryAccessExeption;
import hr.java.fx.company.model.Department;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository for managing Department entities. This class provides implementations
 * for retrieving, saving, and handling `Department` data through database interactions.
 * Supports generic typing for subclasses of `Department`.
 *
 * @param <T> The type of entity managed by this repository, must extend the Department class.
 */
public class DepartmentRepository<T extends Department> extends AbstractRepository<T> {

    private final Class<T> type;

    /**
     * Constructs a new DepartmentRepository for the specified entity type.
     *
     * @param type The specific class of the Department entity being managed.
     */
    public DepartmentRepository(Class<T> type) {
        this.type = type;
    }

    /**
     * Finds a Department entity by its unique ID.
     * Executes a database query to fetch the details of a Department with the given ID.
     *
     * @param  id                       The unique ID of the Department entity to retrieve.
     * @return                          The Department entity with the specified ID.
     * @throws EmptyRepositoryExeption  If no Department entity with the given ID is found.
     * @throws RepositoryAccessExeption If there's an issue accessing the database or executing the query.
     */
    @Override
    public T findById(Long id) {
        try(Connection connection = Database.connectionToDatabase();
            PreparedStatement preparedStatement = connection.prepareStatement(
                    "SELECT ID, NAME, DESCRIPTION FROM DEPARTMENT WHERE ID = ?")) {
            preparedStatement.setLong(1, id);
            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                return extractNewDepartment(resultSet);
            } else {
                throw new EmptyRepositoryExeption("Department with id " + id + " not found");
            }

        } catch (SQLException e) {
            throw new RepositoryAccessExeption(e);
        }
    }

    /**
     * Retrieves all Department entities from the database.
     * Executes a query to fetch all records from the Department table and converts them into a list of entities.
     *
     * @return                          A list of all Department entities found in the database.
     * @throws RepositoryAccessExeption If there's an issue accessing the database or executing the query.
     */
    @Override
    public List<T> findAll() {
        List<T> departmentList = new ArrayList<>();

        try(Connection connection = Database.connectionToDatabase();
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery("SELECT ID, NAME, DESCRIPTION FROM DEPARTMENT")) {

            while (resultSet.next()) {
                departmentList.add(extractNewDepartment(resultSet));
            }
            return departmentList;

        } catch (SQLException e) {
            throw new RepositoryAccessExeption(e);
        }
    }

    /**
     * Saves a new Department entity to the database.
     * Inserts the details of the provided Department entity into the database.
     *
     * @param  entity                   The Department entity to save.
     * @throws RepositoryAccessExeption If there's an issue accessing the database or executing the query.
     */
    @Override
    public void save(T entity) {
        try(Connection connection = Database.connectionToDatabase();
            PreparedStatement preparedStatement = connection.prepareStatement(
                    "INSERT INTO DEPARTMENT (NAME, DESCRIPTION) VALUES (?, ?)")) {

            preparedStatement.setString(1, entity.getName());
            preparedStatement.setString(2, entity.getDescription());
            preparedStatement.executeUpdate();

        } catch (SQLException e) {
            throw new RepositoryAccessExeption(e);
        }
    }

    /**
     * Extracts and creates a new Department entity from the given ResultSet.
     * Converts data from a database row into a Department object.
     *
     * @param  resultSet          The ResultSet containing the Department data.
     * @return                    The constructed Department entity.
     * @throws SQLException       If there's an issue accessing the ResultSet data.
     * @throws ClassCastException If the resulting entity cannot be cast to the expected type.
     */
    private T extractNewDepartment(ResultSet resultSet) throws SQLException {
        Long id = resultSet.getLong("ID");
        String name = resultSet.getString("NAME");
        String description = resultSet.getString("DESCRIPTION");

        if (type.equals(Department.class)) {
            return type.cast(new Department(id, name, description));
        }
        else {
            throw new ClassCastException("Error creating instance of " + type.getName());
        }
    }
}
