package hr.java.fx.company.model;

/**
 * Represents a contract for objects that can send notifications.
 * <p>
 * This interface defines a single method, {@code sendNotification}, which is
 * intended to handle the sending of notifications with a given message.
 * </p>
 *
 * <p>
 * Implementing classes can provide custom logic for sending notifications,
 * such as sending emails, SMS, or other types of communication.
 * </p>
 *
 */

public interface Notifiable {
    String sendNotification(String message);
}
