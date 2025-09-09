package hr.java.fx.company.model;

/**
 * Represents a process for handling grievances.
 * <p>
 * This sealed interface defines a contract for processing grievances
 * and restricts its implementation to the {@link Grievance} class.
 * </p>
 *
 * <p>
 * By using a sealed interface, the scope of implementations is controlled,
 * ensuring that only approved classes can define grievance processing logic.
 * </p>
 *
 */

public sealed interface GrievanceProccess permits Grievance {
    void proccessGrievance();
}
