package hr.java.fx.repository;

import hr.java.fx.company.exeption.EmptyRepositoryExeption;
import hr.java.fx.company.exeption.RepositoryAccessExeption;
import hr.java.fx.company.model.Address;
import hr.java.fx.company.model.Company;
import hr.java.fx.company.model.Department;
import hr.java.fx.company.model.Employee;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository for managing Company entities. This class provides implementation for common
 * data access operations such as finding, retrieving, saving, updating, and deleting company entities.
 * It extends the functionality of the AbstractRepository class to specifically handle entities
 * of type Company or its subclasses.
 *
 * @param <T> The type of entity managed by this repository, must extend the Company class.
 */
public class CompanyRepository<T extends Company> extends AbstractRepository<T> {

    public final Class<T> companyClass;

    /**
     * Constructs a new CompanyRepository for the specified entity type.
     *
     * @param companyClass The class type of the Company entity being managed.
     */
    public CompanyRepository(Class<T> companyClass) {
        this.companyClass = companyClass;
    }

    /**
     * Finds a Company entity by its unique ID.
     * This method retrieves the details of a Company entity with the given ID from the database.
     *
     * @param id                        The unique ID of the Company entity to retrieve.
     * @return                          The Company entity with the specified ID.
     * @throws EmptyRepositoryExeption  If no Company entity with the given ID is found.
     * @throws RepositoryAccessExeption If there's an issue accessing the database or executing the query.
     */
    @Override
    public T findById(Long id) {
        try(Connection connection = Database.connectionToDatabase();
            PreparedStatement statement = connection.prepareStatement(
                    "SELECT COMPANY.* FROM COMPANY WHERE ID = ?")) {
            statement.setLong(1, id);
            ResultSet resultSet = statement.executeQuery();

            if(resultSet.next()) {
                return extractNewCompany(resultSet);
            } else {
                throw new EmptyRepositoryExeption("Company with id " + id + " not found");
            }
        } catch (SQLException e) {
            throw new RepositoryAccessExeption(e);
        }
    }

    /**
     * Retrieves all Company entities from the database.
     * This method fetches all records representing Company entities and returns them as a list.
     *
     * @return                          A list of all Company entities in the database.
     * @throws RepositoryAccessExeption If there's an issue accessing the database or executing the query.
     */
    @Override
    public List<T> findAll() {
        List<T> companyList = new ArrayList<>();
        try(Connection connection = Database.connectionToDatabase();
            Statement statement = connection.createStatement()) {
            ResultSet resultSet = statement.executeQuery("SELECT COMPANY.* FROM COMPANY");
            while (resultSet.next()) {
                companyList.add(extractNewCompany(resultSet));
            }
            return companyList;
        } catch (SQLException e) {
            throw new RepositoryAccessExeption(e);
        }
    }

    /**
     * Saves a new Company entity to the database.
     * The Company entity's details and related records such as employees and departments
     * are persisted in the database. If the entity is saved successfully, its generated ID is set.
     *
     * @param company                   The Company entity to save to the database.
     * @throws RepositoryAccessExeption If there's an issue accessing the database or executing the query.
     */
    @Override
    public void save(T company) {
        try(Connection connection = Database.connectionToDatabase();
            PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO COMPANY (NAME, ADDRESS_ID, PHONE) VALUES (?,?,?)",Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, company.getName());
            statement.setLong(2, company.getAddress().getId());
            statement.setString(3, company.getPhone());
            statement.executeUpdate();

            ResultSet generatedKeys = statement.getGeneratedKeys();
            if(generatedKeys.next()) {
                company.setId(generatedKeys.getLong(1));
            }
            saveRelatedEntities(company, connection);
        } catch (SQLException e) {
            throw new RepositoryAccessExeption(e);
        }
    }

    /**
     * Saves all related entities of the given company (employees and departments).
     *
     * @param company        the company whose entities should be saved
     * @param connection     the active database connection
     * @throws SQLException  if a database access error occurs
     */
    private void saveRelatedEntities(T company, Connection connection) throws SQLException {
        saveEmployees(company, connection);
        saveDepartments(company, connection);
    }

    /**
     * Persists the employees of a company into the COMPANY_EMPLOYEE join table.
     *
     * @param company       the company whose employees should be saved
     * @param connection    the active database connection
     * @throws SQLException if a database access error occurs
     */
    private void saveEmployees(T company, Connection connection) throws SQLException {
        try(PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO COMPANY_EMPLOYEE (COMPANY_ID, EMPLOYEE_ID) VALUES (?,?)")) {
            for(Employee employee : company.getEmployees()) {
                statement.setLong(1, company.getId());
                statement.setLong(2, employee.getId());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    /**
     * Persists the departments of a company into the COMPANY_DEPARTMENT join table.
     *
     * @param company       the company whose departments should be saved
     * @param connection    the active database connection
     * @throws SQLException if a database access error occurs
     */
    private void saveDepartments(T company, Connection connection) throws SQLException {
        try(PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO COMPANY_DEPARTMENT (COMPANY_ID, DEPARTMENT_ID) VALUES (?,?)")) {
            for(Department department : company.getDepartments()) {
                statement.setLong(1, company.getId());
                statement.setLong(2, department.getId());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    /**
     * Extracts and constructs a new Company instance from the given result set.
     *
     * @param resultSet     the result set containing company data
     * @return              a new Company instance with related entities loaded
     * @throws SQLException if a database access error occurs
     */
    private T extractNewCompany(ResultSet resultSet) throws SQLException {
        Long id = resultSet.getLong("ID");
        String name = resultSet.getString("NAME");
        Long addressId = resultSet.getLong("ADDRESS_ID");
        AddressRepository<Address> addressRepository = new AddressRepository<>(Address.class);
        Address address = addressRepository.findById(addressId);
        String phone = resultSet.getString("PHONE");
        List<Employee> employees = getEmployeesFromCompany(id);
        List<Department> departments = getDepartmentsFromCompany(id);

        if(companyClass.equals(Company.class)) {
            return companyClass.cast(new Company(id, name, address, phone, employees, departments));
        } else {
            throw new ClassCastException("Error creating instance of " + companyClass.getName());
        }
    }


    /**
     * Retrieves all employees associated with the given company ID.
     *
     * @param  id the company ID
     * @return a list of employees belonging to the company
     */
    private List<Employee> getEmployeesFromCompany(Long id) {
        List<Employee> employees = new ArrayList<>();

        try(Connection connection = Database.connectionToDatabase();
            PreparedStatement statement = connection.prepareStatement(
                    "SELECT EMPLOYEE_ID FROM COMPANY_EMPLOYEE WHERE COMPANY_ID = ?")) {
            statement.setLong(1, id);
            ResultSet resultSet = statement.executeQuery();

            EmployeeRepository<Employee> employeeRepository = new EmployeeRepository<>(Employee.class);
            while(resultSet.next()) {
                Long employeeId = resultSet.getLong("EMPLOYEE_ID");
                Employee employee = employeeRepository.findById(employeeId);
                if(employee != null) {
                    employees.add(employee);
                }
            }
        } catch (SQLException e) {
            throw new RepositoryAccessExeption(e);
        }
        return employees;
    }

    /**
     * Retrieves all departments associated with the given company ID.
     *
     * @param  id the company ID
     * @return a list of departments belonging to the company
     */
    private List<Department> getDepartmentsFromCompany(Long id) {
        List<Department> departments = new ArrayList<>();

        try(Connection connection = Database.connectionToDatabase();
            PreparedStatement statement = connection.prepareStatement(
                    "SELECT DEPARTMENT_ID FROM COMPANY_DEPARTMENT WHERE COMPANY_ID = ?")) {
            statement.setLong(1, id);
            ResultSet resultSet = statement.executeQuery();

            DepartmentRepository<Department> departmentRepository = new DepartmentRepository<>(Department.class);
            while(resultSet.next()) {
                Long departmentId = resultSet.getLong("DEPARTMENT_ID");
                Department department = departmentRepository.findById(departmentId);
                if(department != null) {
                    departments.add(department);
                }
            }
        } catch (SQLException e) {
            throw new RepositoryAccessExeption(e);
        }
        return departments;
    }

    /**
     * Deletes an existing Company entity from the database, including its associated relationships
     * (e.g., employees and departments).
     *
     * @param  company                  The Company entity to delete.
     * @throws IllegalArgumentException If the company or its ID is null.
     * @throws SQLException             If an SQL error occurs during the deletion.
     */
    public void delete(Company company) throws SQLException {
        if (company == null || company.getId() == null) {
            throw new IllegalArgumentException("Company or company ID cannot be null.");
        }

        String deleteCompanyDepartmentSql = "DELETE FROM COMPANY_DEPARTMENT WHERE COMPANY_ID = ?";
        String deleteCompanyEmployeeSql = "DELETE FROM COMPANY_EMPLOYEE WHERE COMPANY_ID = ?";
        String deleteCompanySql = "DELETE FROM COMPANY WHERE ID = ?";

        try (Connection connection = Database.connectionToDatabase()) {
            connection.setAutoCommit(false);

            try (PreparedStatement ps1 = connection.prepareStatement(deleteCompanyDepartmentSql);
                 PreparedStatement ps2 = connection.prepareStatement(deleteCompanyEmployeeSql);
                 PreparedStatement ps3 = connection.prepareStatement(deleteCompanySql)) {

                ps1.setLong(1, company.getId());
                ps1.executeUpdate();
                ps2.setLong(1, company.getId());
                ps2.executeUpdate();
                ps3.setLong(1, company.getId());
                if (ps3.executeUpdate() == 0) {
                    throw new SQLException("Company with ID " + company.getId() + " not found.");
                }
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw new RepositoryAccessExeption("Error deleting company with ID " + company.getId(), e);
            }
        }
    }

    /**
     * Updates an existing Company entity in the database with the provided data.
     *
     * @param updatedCompany            The updated Company entity with new values.
     * @throws RepositoryAccessExeption If there's an issue accessing the database or executing the query.
     */
    public void update(Company updatedCompany) {
        try(Connection connection = Database.connectionToDatabase();
            PreparedStatement stmt = connection.prepareStatement(
                    "UPDATE COMPANY SET NAME = ?, ADDRESS_ID = ?, PHONE = ? WHERE ID = ?")) {
            stmt.setString(1, updatedCompany.getName());
            stmt.setLong(2, updatedCompany.getAddress().getId());
            stmt.setString(3, updatedCompany.getPhone());
            stmt.setLong(4, updatedCompany.getId());
            stmt.executeUpdate();

        } catch(SQLException e) {
            throw new RepositoryAccessExeption(e);
        }
    }
}
