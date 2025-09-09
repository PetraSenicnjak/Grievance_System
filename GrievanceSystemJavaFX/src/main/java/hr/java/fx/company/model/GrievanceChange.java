package hr.java.fx.company.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Represents a record of changes made to a {@link Grievance}.
 * <p>
 * This class stores details about the previous and updated versions of a grievance,
 * the role responsible for the change, and the timestamp when the change occurred.
 * </p>
 *
 * <p>
 * It includes utility methods for converting both the old and new grievances
 * to human-readable representations, which are useful for logging or auditing purposes.
 * </p>
 *
 * <p>
 * Implements {@link Serializable} to enable persistence or transmission of
 * grievance change records.
 * </p>
 *
 */

public class GrievanceChange implements Serializable {

    private Grievance oldGrievance;
    private Grievance newGrievance;
    private String role;
    private LocalDateTime dateTime;

    public GrievanceChange() {
        this.dateTime = LocalDateTime.now();
    }

    public GrievanceChange(Grievance oldGrievance, Grievance newGrievance, String role, LocalDateTime dateTime) {
        this.oldGrievance = oldGrievance;
        this.newGrievance = newGrievance;
        this.role = role;
        this.dateTime = dateTime;
    }

    public String oldGrievanceToString() {
        String category = this.oldGrievance.getCategory().getName();
        String description = this.oldGrievance.getDescription();
        String employee = this.oldGrievance.getEmployee().getFirstName() + " " +
                this.oldGrievance.getEmployee().getLastName();
        String createdDate = this.oldGrievance.getCreatedDate().toString();
        String resolvedDate = this.oldGrievance.getResolvedDate().toString();
        String status = this.oldGrievance.getStatus().toString();
        return "Grievance:\nCategory: " + category
                + "\nDescription: " + description
                + "\nEmployee: " + employee
                + "\nCreatedDate: " + createdDate
                + "\nResolvedDate: " + resolvedDate
                + "\nStatus: " + status;
    }

    public String newGrievanceToString() {
        String category = this.newGrievance.getCategory().getName();
        String description = this.newGrievance.getDescription();
        String employee = this.newGrievance.getEmployee().getFirstName() + " " +
                this.newGrievance.getEmployee().getLastName();
        String createdDate = this.newGrievance.getCreatedDate().toString();
        String resolvedDate = this.newGrievance.getResolvedDate().toString();
        String status = this.newGrievance.getStatus().toString();
        return "Grievance:\nCategory: " + category
                + "\nDescription: " + description
                + "\nEmployee: " + employee
                + "\nCreatedDate: " + createdDate
                + "\nResolvedDate: " + resolvedDate
                + "\nStatus: " + status;
    }

    public Grievance getOldGrievance() {
        return oldGrievance;
    }

    public void setOldGrievance(Grievance oldGrievance) {
        this.oldGrievance = oldGrievance;
    }

    public Grievance getNewGrievance() {
        return newGrievance;
    }

    public void setNewGrievance(Grievance newGrievance) {
        this.newGrievance = newGrievance;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }
}
