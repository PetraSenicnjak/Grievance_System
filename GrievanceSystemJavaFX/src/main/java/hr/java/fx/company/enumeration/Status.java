package hr.java.fx.company.enumeration;


/**
 * Represents the status of a grievance within the system.
 * This enumeration provides predefined statuses to track the progress or
 * state of a particular entity.
 *
 * <p>
 * The statuses include:
 * <ul>
 *   <li>{@link #OPEN} - Indicates that the grievance is newly created and has not yet been addressed.</li>
 *   <li>{@link #IN_PROGRESS} - Signifies that work has started on the grievance.</li>
 *   <li>{@link #RESOLVED} - Represents a state where the grievance has been resolved or completed.</li>
 *   <li>{@link #CLOSED} - Implies that the grievance has been closed, regardless of its resolution state.</li>
 * </ul>
 * </p>
 *
 */

public enum Status {
    OPEN, IN_PROGRESS, RESOLVED, CLOSED
}
