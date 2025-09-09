package hr.java.fx.repository;

import hr.java.fx.company.enumeration.Status;
import hr.java.fx.company.exeption.EmptyRepositoryExeption;
import hr.java.fx.company.exeption.RepositoryAccessExeption;
import hr.java.fx.company.model.Category;
import hr.java.fx.company.model.Employee;
import hr.java.fx.company.model.Grievance;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository for managing Grievance entities.
 * Provides methods to add, retrieve, update and remove records in the `Grievance` table.
 */

public class GrievanceRepository {

    /**
     * Finds a Grievance entity by its unique ID.
     * Executes a query to retrieve the Grievance with the given ID.
     *
     * @param  id                       The unique ID of the Grievance entity to retrieve.
     * @return                          The Grievance entity with the specified ID.
     * @throws EmptyRepositoryExeption  If no Grievance entity with the given ID is found.
     * @throws RepositoryAccessExeption If there's an issue accessing the database or executing the query.
     */
    public Grievance findById(Long id) {
        try(Connection connection = Database.connectionToDatabase();
            PreparedStatement preparedStatement = connection.prepareStatement(
                    "SELECT GRIEVANCE.* FROM GRIEVANCE WHERE ID = ?")) {

            preparedStatement.setLong(1, id);
            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                return extractNewGrievance(resultSet);
            } else {
                throw new EmptyRepositoryExeption("Grievance with id " + id + " not found");
            }
        } catch (SQLException e) {
            throw new RepositoryAccessExeption(e);
        }
    }

    /**
     * Retrieves all Grievance entities from the database.
     * Executes a query to fetch all records from the Grievance table and converts them into a list.
     *
     * @return                          A list of all Grievance entities.
     * @throws RepositoryAccessExeption If there's a database access error.
     */
    public List<Grievance> findAll() {
        List<Grievance> list = new ArrayList<>();
        try(Connection connection = Database.connectionToDatabase();
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery("SELECT GRIEVANCE.* FROM GRIEVANCE")) {

            while (resultSet.next()) {
                list.add(extractNewGrievance(resultSet));
            }
            return list;
        } catch (SQLException e) {
            throw new RepositoryAccessExeption(e);
        }
    }

    /**
     * Saves a new Grievance entity to the database.
     * Inserts the details of the given Grievance entity into the database.
     *
     * @param  t                        The Grievance entity to save.
     * @throws RepositoryAccessExeption If there's a database access error.
     */
    public void save(Grievance t) {
        try(Connection connection = Database.connectionToDatabase();
            PreparedStatement preparedStatement = connection.prepareStatement(
                    "INSERT INTO GRIEVANCE(CATEGORY_ID, EMPLOYEE_ID, DESCRIPTION, STATUS, " +
                            "CREATED_DATE, RESOLVED_DATE) VALUES(?, ?, ?, ?, ?, ?)")) {

            preparedStatement.setLong(1, t.getCategory().getId());
            preparedStatement.setLong(2, t.getEmployee().getId());
            preparedStatement.setString(3, t.getDescription());
            preparedStatement.setString(4, t.getStatus().toString());
            preparedStatement.setDate(5, Date.valueOf(t.getCreatedDate()));
            preparedStatement.setDate(6, Date.valueOf(t.getResolvedDate()));
            preparedStatement.executeUpdate();

        } catch (SQLException e) {
            throw new RepositoryAccessExeption(e);
        }
    }

    /**
     * Extracts and creates a new Grievance entity from the given ResultSet.
     * Converts data from a database row into a Grievance object, resolving associated Category and Employee instances.
     *
     * @param  resultSet    The ResultSet containing the Grievance entity data.
     * @return              The constructed Grievance entity.
     * @throws SQLException If there's an issue accessing the ResultSet data.
     */
    private Grievance extractNewGrievance(ResultSet resultSet) throws SQLException {
        Long id = resultSet.getLong("ID");
        Long categoryId = resultSet.getLong("CATEGORY_ID");
        Long employeeId = resultSet.getLong("EMPLOYEE_ID");
        String description = resultSet.getString("DESCRIPTION");
        String statusString = resultSet.getString("STATUS");
        LocalDate createdDate = resultSet.getDate("CREATED_DATE").toLocalDate();
        Date resolvedDate = resultSet.getDate("RESOLVED_DATE");
        LocalDate resolvedLocalDate = LocalDate.EPOCH;
        if(resolvedDate != null) {
            resolvedLocalDate = resolvedDate.toLocalDate();
        }

        CategoryRepository<Category> categoryRepository = new CategoryRepository<>(Category.class);
        Category category = categoryRepository.findById(categoryId);

        EmployeeRepository<Employee> employeeRepository = new EmployeeRepository<>(Employee.class);
        Employee employee = employeeRepository.findById(employeeId);

        Status status = Status.valueOf(statusString);

        return new Grievance(id, employee, category, description, status, createdDate, resolvedLocalDate);
    }

    /**
     * Deletes a Grievance entity from the database, including associated data in related tables.
     * Performs a transactional delete operation to remove the specified grievance.
     *
     * @param  grievance                The Grievance entity to delete.
     * @throws IllegalArgumentException If the grievance or grievance ID is null.
     * @throws RepositoryAccessExeption If there's a database access error or the transaction fails.
     */
    public void delete(Grievance grievance) {
        if (grievance == null || grievance.getId() == null) {
            throw new IllegalArgumentException("Grievance or grievance ID cannot be null.");
        }
        String deleteResolverQuery = "DELETE FROM RESOLVER_GRIEVANCE WHERE GRIEVANCE_ID = ?";
        String deleteGrievanceQuery = "DELETE FROM GRIEVANCE WHERE ID = ?";
        try (Connection connection = Database.connectionToDatabase()) {
            connection.setAutoCommit(false);
            deleteTransaction(connection, deleteResolverQuery, deleteGrievanceQuery, grievance);

        } catch (SQLException e) {
            throw new RepositoryAccessExeption("Database error while deleting grievance with ID "
                    + grievance.getId(), e);
        }
    }

    /**
     * Helper method for managing delete process for a Grievance entity.
     *
     * @param  connection           The database connection instance.
     * @param  deleteResolverQuery  Query to delete related records in the `RESOLVER_GRIEVANCE` table.
     * @param  deleteGrievanceQuery Query to delete the record in the `GRIEVANCE` table.
     * @param  grievance            The Grievance entity to delete.
     * @throws SQLException         If an error occurs during the transactional operation.
     */
    private void deleteTransaction(Connection connection, String deleteResolverQuery,
                       String deleteGrievanceQuery, Grievance grievance) throws SQLException {
        try (PreparedStatement psResolver = connection.prepareStatement(deleteResolverQuery);
             PreparedStatement psGrievance = connection.prepareStatement(deleteGrievanceQuery)) {

            psResolver.setLong(1, grievance.getId());
            psResolver.executeUpdate();
            psGrievance.setLong(1, grievance.getId());
            int affectedRows = psGrievance.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Grievance with ID " + grievance.getId() + " not found.");
            }
            connection.commit();

        } catch (SQLException e) {
            connection.rollback();
            throw new RepositoryAccessExeption("Error deleting grievance with ID " + grievance.getId(), e);
        }
    }

    /**
     * Updates an existing Grievance entity in the database.
     * Updates the `RESOLVED_DATE` and `STATUS` fields for the given grievance.
     *
     * @param  grievance                The Grievance entity to update with new data.
     * @throws RepositoryAccessExeption If there's a database access error.
     */
    public void update(Grievance grievance) {
        try(Connection connection = Database.connectionToDatabase();
            PreparedStatement stmt = connection.prepareStatement(
                    "UPDATE GRIEVANCE SET RESOLVED_DATE = ?, STATUS = ? WHERE ID = ?")) {
            stmt.setDate(1, Date.valueOf(grievance.getResolvedDate()));
            stmt.setString(2, grievance.getStatus().toString());
            stmt.setLong(3, grievance.getId());
            stmt.executeUpdate();

        } catch(SQLException e) {
            throw new RepositoryAccessExeption(e);
        }
    }
}