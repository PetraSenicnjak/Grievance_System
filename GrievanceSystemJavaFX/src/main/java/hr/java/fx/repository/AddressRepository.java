package hr.java.fx.repository;

import hr.java.fx.company.exeption.EmptyRepositoryExeption;
import hr.java.fx.company.exeption.RepositoryAccessExeption;
import hr.java.fx.company.model.Address;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;


/**
 * Repository for managing Address entities. This class provides implementation for common
 * data access operations such as finding by ID, retrieving all entities, and saving one.
 * It extends the functionality of the AbstractRepository class to specifically handle entities
 * of type Address or its subclasses.
 *
 * @param <T> The type of entity managed by this repository, must extend the Address class.
 */
public class AddressRepository<T extends Address> extends AbstractRepository<T> {

    public final Class<T> type;

    /**
     * Constructs a new AddressRepository for the specified entity type.
     *
     * @param type The class type of the Address entity being managed.
     */
    public AddressRepository(Class<T> type) {
        this.type = type;
    }

    /**
     * Finds an Address entity by its unique ID.
     * This method retrieves the details of the Address entity with the given ID from the database.
     *
     * @param  id                       The unique ID of the Address entity to retrieve.
     * @return                          The Address entity with the specified ID.
     * @throws EmptyRepositoryExeption  If no Address entity with the given ID is found.
     * @throws RepositoryAccessExeption If there's an issue accessing the database or executing the query.
     */
    @Override
    public T findById(Long id) {
        try(Connection connection = Database.connectionToDatabase();
            PreparedStatement stmt = connection.prepareStatement(
                    "SELECT ADDRESS.* FROM ADDRESS WHERE ID = ?")) {

            stmt.setLong(1, id);
            ResultSet resultSet = stmt.executeQuery();

            if(resultSet.next()) {
                return extractNewAddress(resultSet);
            } else {
                throw new EmptyRepositoryExeption("Address with id " + id + " not found!");
            }

        } catch (SQLException e) {
            throw new RepositoryAccessExeption(e);
        }
    }

    /**
     * Retrieves all Address entities from the database.
     * This method fetches all records representing Address entities and returns them as a list.
     *
     * @return                          A list of all Address entities in the database.
     * @throws RepositoryAccessExeption If there's an issue accessing the database or executing the query.
     */
    @Override
    public List<T> findAll() {
        List<T> addresses = new ArrayList<>();

        try (Connection connection = Database.connectionToDatabase();
            Statement stmt = connection.createStatement();
            ResultSet resultSet = stmt.executeQuery("SELECT ADDRESS.* FROM ADDRESS")) {

            while(resultSet.next()) {
                addresses.add(extractNewAddress(resultSet));
            }

            return addresses;

        } catch (SQLException e) {
            throw new RepositoryAccessExeption(e);
        }
    }

    /**
     * Saves a new Address entity to the database.
     * The Address entity's details such as street, city, house number, and postal code are
     * inserted into the database.
     *
     * @param  entity                   The Address entity to save to the database.
     * @throws RepositoryAccessExeption If there's an issue accessing the database or executing the query.
     */
    @Override
    public void save(T entity) {
        try (Connection connection = Database.connectionToDatabase();
            PreparedStatement stmt = connection.prepareStatement(
                    "INSERT INTO ADDRESS(STREET, CITY, HOUSE_NUMBER, POSTAL_CODE) VALUES(?,?,?,?)")) {

            stmt.setString(1, entity.getStreet());
            stmt.setString(2, entity.getCity());
            stmt.setString(3, entity.getHouseNumber());
            stmt.setString(4, entity.getPostalCode());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryAccessExeption(e);
        }
    }

    /**
     * Extracts and constructs a new Address entity from the given ResultSet.
     * This method transforms the data from a ResultSet row into an Address instance.
     *
     * @param  resultSet          The ResultSet containing the data for the Address entity.
     * @return                    The constructed Address entity.
     * @throws SQLException       If there's an issue accessing the ResultSet data.
     * @throws ClassCastException If the entity type cannot be cast to Address.
     */
    private T extractNewAddress(ResultSet resultSet) throws SQLException {
        Long id = resultSet.getLong("ID");
        String street = resultSet.getString("STREET");
        String houseNumber = resultSet.getString("CITY");
        String city = resultSet.getString("HOUSE_NUMBER");
        String postalCode = resultSet.getString("POSTAL_CODE");

        if(type.equals(Address.class)) {
            return type.cast(new Address(id, street, city, houseNumber, postalCode));
        } else {
            throw new ClassCastException("Error creating instance of " + type.getName());
        }
    }
}
