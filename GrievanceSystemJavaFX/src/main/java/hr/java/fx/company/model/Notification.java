package hr.java.fx.company.model;

import java.time.LocalDateTime;

/**
 * Represents a notification containing a message and the date and time it was created.
 *
 * <p>This record is an immutable data structure that consists of:
 * <ul>
 *     <li>A {@code message} that stores the content of the notification.</li>
 *     <li>A {@code dateTime} that stores the timestamp of when the notification was generated.</li>
 * </ul>
 *
 * @param message  the content of the notification
 * @param dateTime the timestamp of the notification
 */

public record Notification(String message, LocalDateTime dateTime) {
}
