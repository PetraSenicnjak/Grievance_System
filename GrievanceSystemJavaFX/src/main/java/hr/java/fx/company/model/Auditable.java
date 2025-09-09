package hr.java.fx.company.model;

import java.time.LocalDate;


/**
 * The {@code Auditable} interface defines a contract for objects that require
 * auditing capabilities, such as tracking their creation and resolution dates.
 *
 * <p>Classes implementing this interface should provide mechanisms for recording
 * and retrieving the timestamps of when the object was created and when it was resolved.
 * These timestamps are represented using {@link LocalDate}.
 *
 * <p>This interface is useful in scenarios where tracking lifecycle events is
 * necessary, such as issue tracking systems, data logs, or historical record management.
 */

public interface Auditable {
    LocalDate getCreatedDate();
    LocalDate getResolvedDate();
    void setResolvedDate(LocalDate resolvedDate);
    void setCreatedDate(LocalDate createdDate);
}
