package hr.java.fx.repository;

import hr.java.fx.company.exeption.EmptyRepositoryExeption;
import hr.java.fx.company.exeption.RepositoryAccessExeption;
import hr.java.fx.company.model.Category;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository for managing Category entities. This class provides implementation for common
 * data access operations such as finding by ID, retrieving all entities, and saving entities.
 * It extends the functionality of the AbstractRepository class to specifically handle entities
 * of type Category or its subclasses.
 *
 * @param <T> The type of entity managed by this repository, must extend the Category class.
 */
public class CategoryRepository<T extends Category> extends AbstractRepository<T> {

    private final Class<T> type;

    /**
     * Constructs a new CategoryRepository for the specified entity type.
     *
     * @param type The class type of the Category entity being managed.
     */
    public CategoryRepository(Class<T> type) {
        this.type = type;
    }

    /**
     * Finds a Category entity by its unique ID.
     * This method retrieves the details of a Category entity with the given ID from the database.
     *
     * @param  id                       The unique ID of the Category entity to retrieve.
     * @return                          The Category entity with the specified ID.
     * @throws EmptyRepositoryExeption  If no Category entity with the given ID is found.
     * @throws RepositoryAccessExeption If there's an issue accessing the database or executing the query.
     */
    @Override
    public T findById(Long id) {
        try(Connection connection = Database.connectionToDatabase();
            PreparedStatement preparedStatement = connection.prepareStatement(
                    "SELECT ID, NAME, DESCRIPTION FROM CATEGORY WHERE ID = ?")) {
            preparedStatement.setLong(1, id);
            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                return extractNewCategory(resultSet);
            } else {
                throw new EmptyRepositoryExeption("Category with id " + id + " not found");
            }

        } catch (SQLException e) {
            throw new RepositoryAccessExeption(e);
        }
    }

    /**
     * Retrieves all Category entities from the database.
     * This method fetches all records representing Category entities and returns them as a list.
     *
     * @return                          A list of all Category entities in the database.
     * @throws RepositoryAccessExeption If there's an issue accessing the database or executing the query.
     */
    @Override
    public List<T> findAll() {
        List<T> categoryList = new ArrayList<>();

        try(Connection connection = Database.connectionToDatabase();
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery("SELECT ID, NAME, DESCRIPTION FROM CATEGORY")) {

            while (resultSet.next()) {
                categoryList.add(extractNewCategory(resultSet));
            }
            return categoryList;

        } catch (SQLException e) {
            throw new RepositoryAccessExeption(e);
        }
    }

    /**
     * Saves a new Category entity to the database.
     * The Category entity's details such as name and description are inserted into the database.
     *
     * @param  entity                   The Category entity to save to the database.
     * @throws RepositoryAccessExeption If there's an issue accessing the database or executing the query.
     */
    @Override
    public void save(T entity) {
        try(Connection connection = Database.connectionToDatabase();
            PreparedStatement preparedStatement = connection.prepareStatement(
                    "INSERT INTO CATEGORY (NAME, DESCRIPTION) VALUES (?, ?)")) {

            preparedStatement.setString(1, entity.getName());
            preparedStatement.setString(2, entity.getDescription());
            preparedStatement.executeUpdate();

        } catch (SQLException e) {
            throw new RepositoryAccessExeption(e);
        }
    }

    /**
     * Extracts and constructs a new Category entity from the given ResultSet.
     * This method transforms the data from a ResultSet row into a Category instance.
     *
     * @param  resultSet          The ResultSet containing the data for the Category entity.
     * @return                    The constructed Category entity.
     * @throws SQLException       If there's an issue accessing the ResultSet data.
     * @throws ClassCastException If the entity type cannot be cast to Category.
     */
    private T extractNewCategory(ResultSet resultSet) throws SQLException {
        Long id = resultSet.getLong("ID");
        String name = resultSet.getString("NAME");
        String description = resultSet.getString("DESCRIPTION");
        if (type.equals(Category.class)) {
            return type.cast(new Category(id, name, description));
        }
        else {
            throw new ClassCastException("Error creating instance of " + type.getName());
        }
    }
}