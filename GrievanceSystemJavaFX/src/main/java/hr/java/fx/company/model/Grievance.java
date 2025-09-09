package hr.java.fx.company.model;

import hr.java.fx.company.enumeration.Status;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Represents a grievance or complaint raised by an employee.
 * <p>
 * This class includes details about the employee who raised the grievance,
 * its category, description, status, and the dates it was created and resolved.
 * <p>
 * It extends {@link Entity}, implements {@link GrievanceProccess}, and
 * is marked as `non-sealed`, allowing other classes to extend it while being
 * concrete.
 * </p>
 *
 * <p>
 * A {@code GrievanceBuilder} inner class is provided for easier creation of
 * {@code Grievance} objects, offering a flexible builder pattern.
 * </p>
 *
 * <p>
 * The class utilizes SLF4J for logging, ensuring processing of grievances
 * is properly tracked.
 * </p>
 *
 */

public non-sealed class Grievance extends Entity implements GrievanceProccess, Serializable, Auditable {

    private static final Logger logger = LoggerFactory.getLogger(Grievance.class);

    private Employee employee;
    private Category category;
    private String description;
    private Status status;
    private LocalDate createdDate;
    private LocalDate resolvedDate;

    public Grievance(Long id, Employee employee, Category category, String description,
                     Status status, LocalDate createdDate, LocalDate resolvedDate) {
        super(id);
        this.employee = employee;
        this.category = category;
        this.description = description;
        this.status = status;
        this.createdDate = createdDate;
        this.resolvedDate = resolvedDate;
    }

    public Grievance(Employee employee,Category category, String description, Status status,
                     LocalDate createdDate, LocalDate resolvedDate) {
        super();
        this.employee = employee;
        this.category = category;
        this.description = description;
        this.status = status;
        this.createdDate = createdDate;
        this.resolvedDate = resolvedDate;
    }


    public static class GrievanceBuilder {
        private Employee employee;
        private Category category;
        private String description;
        private Status status;
        private LocalDate createdDate;
        private LocalDate resolvedDate;

        public GrievanceBuilder setEmployee(Employee employee) {
            this.employee = employee;
            return this;
        }

        public GrievanceBuilder setCategory(Category category) {
            this.category = category;
            return this;
        }

        public GrievanceBuilder setDescription(String description) {
            this.description = description;
            return this;
        }

        public GrievanceBuilder setStatus(Status status) {
            this.status = status;
            return this;
        }

        public GrievanceBuilder setCreatedDate(LocalDate createdDate) {
            this.createdDate = createdDate;
            return this;
        }

        public GrievanceBuilder setResolvedDate(LocalDate resolvedDate) {
            this.resolvedDate = resolvedDate;
            return this;
        }

        public Grievance build() {
            return new Grievance(employee, category, description, status, createdDate, resolvedDate);
        }
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    @Override
    public LocalDate getCreatedDate() {
        return createdDate;
    }

    @Override
    public void setCreatedDate(LocalDate createdDate) {
        this.createdDate = createdDate;
    }

    @Override
    public LocalDate getResolvedDate() {
        if(resolvedDate == null) {
            return LocalDate.EPOCH;
        }
        return resolvedDate;
    }

    @Override
    public void setResolvedDate(LocalDate resolvedDate) {
        this.resolvedDate = resolvedDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    @Override
    public void proccessGrievance() {
        logger.info("Processing grievance...");
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Grievance grievance)) return false;
        if (!super.equals(o)) return false;
        return Objects.equals(employee, grievance.employee) && Objects.equals(category, grievance.category)
                && Objects.equals(description, grievance.description)
                && status == grievance.status
                && Objects.equals(createdDate, grievance.createdDate)
                && Objects.equals(resolvedDate, grievance.resolvedDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), employee, category, description, status, createdDate, resolvedDate);
    }
}
