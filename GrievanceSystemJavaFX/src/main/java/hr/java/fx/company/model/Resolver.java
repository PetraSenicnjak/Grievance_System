package hr.java.fx.company.model;

import java.io.Serializable;
import java.util.List;
import java.util.Objects;

/**
 * Represents a resolver in the system who is responsible for handling grievances.
 * <p>
 * The {@code Resolver} class extends the {@link Person} class and implements
 * {@link Serializable}, adding additional information such as the resolver's
 * department, email address, and a list of grievances they are managing.
 * </p>
 */

public class Resolver extends Person implements Serializable, Notifiable {

    private Department department;
    private String email;
    private List<Grievance> grievances;

    public Resolver(Long id, String firstName, String lastName, Department department, String email,
                    List<Grievance> grievances) {
        super(id, firstName, lastName);
        this.department = department;
        this.email = email;
        this.grievances = grievances;
    }

    public Resolver(String firstName, String lastName, Department department, String email,
                    List<Grievance> grievances) {
        super(firstName, lastName);
        this.department = department;
        this.email = email;
        this.grievances = grievances;
    }

    @Override
    public String toString() {
        if(this.getFirstName() != null) {
            return this.getFirstName() + " " + this.getLastName();
        } else
            return "Resolver not found";
    }

    public Resolver() {}

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public List<Grievance> getGrievances() {
        return grievances;
    }

    public void setGrievances(List<Grievance> grievances) {
        this.grievances = grievances;
    }

    @Override
    public String sendNotification(String message) {
        if(message.equalsIgnoreCase("Grievance received")) {
            return "The Grievance has been successfully\nreceived and will be processed by\n"
                    +this.getFirstName()+" "+this.getLastName();
        } else {
            return "The Grievance has been successfully\nresolved and will be closed";
        }
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Resolver resolver)) return false;
        if (!super.equals(o)) return false;
        return Objects.equals(department, resolver.department) && Objects.equals(email, resolver.email)
                && Objects.equals(grievances, resolver.grievances);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), department, email, grievances);
    }
}
