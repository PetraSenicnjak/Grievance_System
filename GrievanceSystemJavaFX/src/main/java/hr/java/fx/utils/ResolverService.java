package hr.java.fx.utils;

import hr.java.fx.company.model.Resolver;
import hr.java.fx.repository.ResolverRepository;

import java.time.LocalDate;
import java.util.List;


/**
 * The {@code ResolverService} class provides services for managing and querying
 * {@link Resolver} objects. It interacts with a {@link ResolverRepository} to fetch
 * and process resolver-related data.
 *
 * <p>One key feature of this service is the ability to filter resolvers based on certain
 * criteria, such as retrieving those who resolved grievances today.
 *
 * @see Resolver
 * @see ResolverRepository
 */
public class ResolverService {
    private final ResolverRepository<Resolver> resolverRepository;

    /**
     * Constructs a new {@code ResolverService} with the specified {@link ResolverRepository}.
     *
     * @param resolverRepository the repository used for managing {@link Resolver} data
     */
    public ResolverService(ResolverRepository<Resolver> resolverRepository) {
        this.resolverRepository = resolverRepository;
    }


    /**
     * Retrieves a list of resolvers who have resolved grievances on the current day.
     *
     * <p>This method queries all resolvers from the repository and filters them by checking
     * if they have any grievances with a resolved date matching today's date.
     *
     * @return a list of {@link Resolver} objects who resolved grievances today
     */
    public List<Resolver> getResolversWhoResolvedToday() {
        return resolverRepository.findAll().stream()
                .filter(resolver -> resolver.getGrievances().stream()
                        .filter(grievance -> grievance.getResolvedDate() != null)
                        .anyMatch(grievance -> grievance.getResolvedDate().isEqual(LocalDate.now()))
                )
                .toList();
    }

}
