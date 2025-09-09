package hr.java.fx.repository;

import hr.java.fx.company.exeption.EmptyRepositoryExeption;
import hr.java.fx.company.exeption.RepositoryAccessExeption;
import hr.java.fx.company.model.Department;
import hr.java.fx.company.model.Employee;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository class for managing Employee entities.
 * This class provides methods for interacting with the database,
 * such as saving, retrieving, updating, and deleting Employee objects.
 * Supports generic type for handling subclasses of Employee.
 *
 * @param <T> The type of entity managed by this repository, must extend the Employee class.
 */
public class EmployeeRepository<T extends Employee> extends AbstractRepository<T> {

    private final Class<T> type;

    /**
     * Constructs a new EmployeeRepository for the specified entity type.
     *
     * @param type The specific class of the Employee entity being managed.
     */
    public EmployeeRepository(Class<T> type) {
        this.type = type;
    }

    /**
     * Finds an Employee entity by its unique ID.
     * Executes a database query to fetch the details of an Employee with the given ID.
     *
     * @param  id                       The unique ID of the Employee entity to retrieve.
     * @return                          The Employee entity with the specified ID.
     * @throws EmptyRepositoryExeption  If no Employee entity with the given ID is found.
     * @throws RepositoryAccessExeption If there's an issue accessing the database or executing the query.
     */
    @Override
    public T findById(Long id) {
        try(Connection connection = Database.connectionToDatabase();
            PreparedStatement preparedStatement = connection.prepareStatement(
                    "SELECT EMPLOYEE.* FROM EMPLOYEE WHERE ID = ?")) {
            preparedStatement.setLong(1, id);

            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                return extractNewEmployee(resultSet);
            } else {
                throw new EmptyRepositoryExeption("Employee with id " + id + " not found");
            }
        } catch (SQLException e) {
            throw new RepositoryAccessExeption(e);
        }
    }

    /**
     * Retrieves all Employee entities from the database.
     * Executes a query to fetch all records from the Employee table and converts them into a list of entities.
     *
     * @return                          A list of all Employee entities found in the database.
     * @throws RepositoryAccessExeption If there's an issue accessing the database or executing the query.
     */
    @Override
    public List<T> findAll() {
        List<T> employees = new ArrayList<>();
        try(Connection connection = Database.connectionToDatabase();
            Statement statement = connection.createStatement()) {
            ResultSet resultSet = statement.executeQuery("SELECT EMPLOYEE.* FROM EMPLOYEE");
            while (resultSet.next()) {
                employees.add(extractNewEmployee(resultSet));
            }
            return employees;
        } catch (SQLException e) {
            throw new RepositoryAccessExeption(e);
        }
    }

    /**
     * Saves a new Employee entity to the database.
     * Inserts the details of the provided Employee entity into the database.
     *
     * @param  employee                 The Employee entity to save.
     * @throws RepositoryAccessExeption If there's an issue accessing the database or executing the query.
     */
    @Override
    public void save(T employee) {
        try(Connection connection = Database.connectionToDatabase();
            PreparedStatement preparedStatement = connection.prepareStatement(
                    "INSERT INTO EMPLOYEE(FIRST_NAME, LAST_NAME, DEPARTMENT_ID, EMAIL, FILE_PATH) VALUES(?,?,?,?,?)")) {
            preparedStatement.setString(1, employee.getFirstName());
            preparedStatement.setString(2, employee.getLastName());
            preparedStatement.setLong(3, employee.getDepartment().getId());
            preparedStatement.setString(4, employee.getEmail());
            preparedStatement.setString(5, employee.getImagePath());
            preparedStatement.executeUpdate();

        } catch (SQLException e) {
            throw new RepositoryAccessExeption(e);
        }
    }

    /**
     * Extracts and creates a new Employee entity from the given ResultSet.
     * Converts data from a database row into an Employee object, including related Department data.
     *
     * @param  resultSet          The ResultSet containing the Employee data.
     * @return                    The constructed Employee entity.
     * @throws SQLException       If there's an issue accessing the ResultSet data.
     * @throws ClassCastException If the resulting entity cannot be cast to the expected type.
     */
    private T extractNewEmployee(ResultSet resultSet) throws SQLException {
        Long id = resultSet.getLong("ID");
        String firstName = resultSet.getString("FIRST_NAME");
        String lastName = resultSet.getString("LAST_NAME");
        Long departmentId = resultSet.getLong("DEPARTMENT_ID");
        DepartmentRepository<Department> departmentRepository = new DepartmentRepository<>(Department.class);
        Department department = departmentRepository.findById(departmentId);
        String email = resultSet.getString("EMAIL");
        String imagePath = resultSet.getString("FILE_PATH");

        if (type.equals(Employee.class)) {
            return type.cast(new Employee(id, firstName, lastName, department, email, imagePath));
        }
        else {
            throw new ClassCastException("Error creating instance of " + type.getName());
        }
    }

    /**
     * Deletes an existing Employee entity from the database.
     * Executes a database delete operation for the specified Employee.
     *
     * @param  employee                 The Employee entity to delete.
     * @throws IllegalArgumentException If the employee or its ID is null.
     * @throws RepositoryAccessExeption If there's an issue with the database operation.
     */
    public void delete(Employee employee) {
        if (employee == null || employee.getId() == null) {
            throw new IllegalArgumentException("Employee or employee ID cannot be null.");
        }

        try (Connection connection = Database.connectionToDatabase();
             PreparedStatement ps = connection.prepareStatement("DELETE FROM EMPLOYEE WHERE ID = ?")) {

            ps.setLong(1, employee.getId());
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Employee with ID " + employee.getId() + " not found.");
            }

        } catch (SQLException e) {
            throw new RepositoryAccessExeption("Error deleting employee with ID " + employee.getId(), e);
        }
    }

    /**
     * Updates an existing Employee entity in the database with new values.
     * Executes a database update operation to modify the record of the specified Employee.
     *
     * @param  employee                 The Employee entity to update.
     * @throws RepositoryAccessExeption If there's an issue with the database operation.
     */
    public void update(Employee employee) {
        try(Connection connection = Database.connectionToDatabase();
        PreparedStatement stmt = connection.prepareStatement(
                "UPDATE EMPLOYEE SET FIRST_NAME = ?, LAST_NAME = ?, DEPARTMENT_ID = ?, " +
                        "EMAIL = ? WHERE ID = ?")) {
            stmt.setString(1, employee.getFirstName());
            stmt.setString(2, employee.getLastName());
            stmt.setLong(3, employee.getDepartment().getId());
            stmt.setString(4, employee.getEmail());
            stmt.setLong(5, employee.getId());

            stmt.executeUpdate();

        } catch(SQLException e) {
            throw new RepositoryAccessExeption(e);
        }
    }
}
