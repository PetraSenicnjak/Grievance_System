package hr.java.fx.company.generic;

import java.util.List;
import java.util.function.Predicate;

/**
 * A generic utility class for filtering a list of items based on specified criteria.
 * <p>
 * This class applies a given {@link Predicate} to filter the items in the provided list
 * and stores the resulting filtered items.
 * </p>
 *
 * @param <T> the type of elements in the list
 *
 */
public class FilterByCriteriaGeneric<T> {

    private final List<T> list;

    /**
     * Constructs a {@code FilterByCriteriaGeneric} object by filtering the provided list
     * using the given criteria.
     *
     * @param items    the list of items to filter
     * @param criteria the filtering criteria defined as a {@link Predicate}
     */
    public FilterByCriteriaGeneric(List<T> items, Predicate<T> criteria) {
        list = items.stream()
                .filter(criteria)
                .toList();
    }

    /**
     * Returns the filtered list of items.
     *
     * @return a list containing items that meet the specified criteria
     */
    public List<T> getList() {
        return list;
    }

}