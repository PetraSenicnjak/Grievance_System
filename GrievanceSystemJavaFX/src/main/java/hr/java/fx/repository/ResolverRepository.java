package hr.java.fx.repository;

import hr.java.fx.company.exeption.EmptyRepositoryExeption;
import hr.java.fx.company.exeption.RepositoryAccessExeption;
import hr.java.fx.company.model.Department;
import hr.java.fx.company.model.Grievance;
import hr.java.fx.company.model.Resolver;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository for managing Resolver entities.
 Provides methods to add, retrieve, update and remove records in the `Resolver` table.
 *
 * @param <T> The type of entity being managed, must extend Resolver.
 */
public class ResolverRepository<T extends Resolver> extends AbstractRepository<T> {

    public final Class<T> type;

    /**
     * Constructs a new ResolverRepository for the specified entity type.
     *
     * @param resolverClass The specific class of the Resolver entity being managed.
     */
    public ResolverRepository(Class<T> resolverClass) {
        this.type = resolverClass;
    }

    /**
     * Finds a Resolver entity by its unique ID.
     * Executes a query to fetch the Resolver with the given ID.
     *
     * @param  id                       The unique ID of the Resolver entity to retrieve.
     * @return                          The Resolver entity with the specified ID.
     * @throws EmptyRepositoryExeption  If no Resolver entity with the given ID is found.
     * @throws RepositoryAccessExeption If there's an issue accessing the database.
     */
    @Override
    public T findById(Long id) {
        try(Connection connection = Database.connectionToDatabase();
            PreparedStatement preparedStatement = connection.prepareStatement(
                    "SELECT RESOLVER.* FROM RESOLVER WHERE ID = ?")) {
            preparedStatement.setLong(1, id);

            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                return extractNewResolver(resultSet);
            } else {
                throw new EmptyRepositoryExeption("Resolver with id " + id + " not found");
            }
        } catch (SQLException e) {
            throw new RepositoryAccessExeption(e);
        }
    }

    /**
     * Retrieves all Resolver entities from the database.
     * Executes a query to fetch all records from the RESOLVER table.
     *
     * @return                          A list of all Resolver entities.
     * @throws RepositoryAccessExeption If there's an issue accessing the database.
     */
    @Override
    public List<T> findAll() {
        List<T> resolvers = new ArrayList<>();
        try(Connection connection = Database.connectionToDatabase();
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery("SELECT RESOLVER.* FROM RESOLVER")) {
            while (resultSet.next()) {
                resolvers.add(extractNewResolver(resultSet));
            }
            return resolvers;
        } catch (SQLException e) {
            throw new RepositoryAccessExeption(e);
        }
    }

    /**
     * Saves a new Resolver entity to the database.
     * Inserts the details of the given Resolver entity, as well as its associated grievances.
     *
     * @param  resolver                 The Resolver entity to save.
     * @throws RepositoryAccessExeption If there's an issue accessing the database.
     */
    @Override
    public void save(T resolver) {
        try(Connection connection = Database.connectionToDatabase();
            PreparedStatement preparedStatement = connection.prepareStatement(
                    "INSERT INTO RESOLVER(FIRST_NAME, LAST_NAME, DEPARTMENT_ID, EMAIL) VALUES(?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS)) {
            preparedStatement.setString(1, resolver.getFirstName());
            preparedStatement.setString(2, resolver.getLastName());
            preparedStatement.setLong(3, resolver.getDepartment().getId());
            preparedStatement.setString(4, resolver.getEmail());
            preparedStatement.executeUpdate();

            ResultSet resultSet = preparedStatement.getGeneratedKeys();
            if (resultSet.next()) {
                resolver.setId(resultSet.getLong(1));
            }
            saveGrievances(resolver, connection);

        } catch (SQLException e) {
            throw new RepositoryAccessExeption(e);
        }
    }

    /**
     * Saves the associations between a Resolver and its Grievances in the database.
     * Inserts records into the RESOLVER_GRIEVANCE table.
     *
     * @param  resolver                 The Resolver entity whose grievances are being saved.
     * @param  connection               The active database connection.
     * @throws SQLException             If there's an error during the database operation.
     * @throws RepositoryAccessExeption If there's an issue accessing the database or resolving references.
     */
    private void saveGrievances(T resolver, Connection connection) throws SQLException {
        try(PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO RESOLVER_GREVIENCE (RESOLVER_ID, GRIEVANCE_ID) VALUES(?,?)")) {
            for (Grievance grievance : resolver.getGrievances()) {
                preparedStatement.setLong(1, resolver.getId());
                preparedStatement.setLong(2, grievance.getId());
                preparedStatement.addBatch();
            }
            preparedStatement.executeBatch();
        } catch (SQLException | EmptyRepositoryExeption e) {
            throw new RepositoryAccessExeption(e);
        }
    }

    /**
     * Extracts and creates a new Resolver entity from the given ResultSet.
     * Resolves related Department and Grievance objects to construct the Resolver instance.
     *
     * @param  resultSet          The ResultSet containing the Resolver entity data.
     * @return                    The constructed Resolver entity.
     * @throws SQLException       If there's an issue accessing the ResultSet data.
     * @throws ClassCastException If there's a type mismatch when constructing the Resolver instance.
     */
    private T extractNewResolver(ResultSet resultSet) throws SQLException {
        Long id = resultSet.getLong("ID");
        String firstName = resultSet.getString("FIRST_NAME");
        String lastName = resultSet.getString("LAST_NAME");
        Long departmentId = resultSet.getLong("DEPARTMENT_ID");
        String email = resultSet.getString("EMAIL");
        DepartmentRepository<Department> departmentRepository = new DepartmentRepository<>(Department.class);
        Department department = departmentRepository.findById(departmentId);
        List<Grievance> grievances = getGrievancesFromResolver(id);

        if (type.equals(Resolver.class)) {
            return type.cast(new Resolver(id, firstName, lastName, department, email, grievances));
        }
        else {
            throw new ClassCastException("Error creating instance of " + type.getName());
        }
    }

    /**
     * Retrieves all grievances associated with a given Resolver ID.
     * Executes a query to fetch grievances from the RESOLVER_GRIEVANCE table.
     *
     * @param  id                       The ID of the Resolver whose grievances are being retrieved.
     * @return                          A list of Grievance entities associated with the Resolver.
     * @throws RepositoryAccessExeption If there's an issue accessing the database.
     */
    private static List<Grievance> getGrievancesFromResolver(Long id) {
        List<Grievance> grievances = new ArrayList<>();
        try(Connection connection = Database.connectionToDatabase();
            PreparedStatement preparedStatement = connection.prepareStatement(
                    "SELECT GRIEVANCE_ID FROM RESOLVER_GRIEVANCE WHERE RESOLVER_ID = ?")) {
            preparedStatement.setLong(1, id);
            ResultSet resultSet = preparedStatement.executeQuery();

            GrievanceRepository grievanceRepository = new GrievanceRepository();
            while (resultSet.next()) {
                Long grievanceId = resultSet.getLong("GRIEVANCE_ID");
                Grievance grievance = grievanceRepository.findById(grievanceId);
                if(grievance != null) {
                    grievances.add(grievance);
                }
            }
        } catch (SQLException e) {
            throw new RepositoryAccessExeption(e);
        }
        return grievances;
    }

    /**
     * Adds a new grievance entry for the given resolver in the database.
     *
     * @param  resolver                 the resolver assigned to the grievance
     * @param  grievance                the grievance to be linked with the resolver
     * @throws RepositoryAccessExeption if a database access error occurs
     */
    public void addNewGrievance(Resolver resolver, Grievance grievance) {
        try(Connection connection = Database.connectionToDatabase();
            PreparedStatement preparedStatement = connection.prepareStatement(
                    "INSERT INTO RESOLVER_GRIEVANCE(RESOLVER_ID, GRIEVANCE_ID) VALUES(?,?)")) {
            preparedStatement.setLong(1, resolver.getId());
            preparedStatement.setLong(2, grievance.getId());
            preparedStatement.executeUpdate();

        } catch (SQLException e) {
            throw new RepositoryAccessExeption(e);
        }
    }
}