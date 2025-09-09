package hr.java.fx.company.exeption;

/**
 * Represents a custom exception that is thrown when an employee is not found.
 * <p>
 * This exception is used to indicate situations where a requested employee
 * record cannot be located in the system.
 * </p>
 *
 * <p>
 * Provides constructors to include custom messages, causes, and other advanced options.
 * </p>
 *
 */
public class EmployeeNotFoundException extends Exception {

    /**
     * Constructs a new exception with the specified detail message.
     *
     * @param message the detail message.
     */
    public EmployeeNotFoundException(String message) {
        super(message);
    }

    /**
     * Constructs a new exception with the specified detail message and cause.
     *
     * @param message the detail message.
     * @param cause   the cause of the exception.
     */
    public EmployeeNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs a new exception with the specified cause.
     *
     * @param cause the cause of the exception.
     */
    public EmployeeNotFoundException(Throwable cause) {
        super(cause);
    }

    /**
     * Constructs a new exception with the specified detail message, cause,
     * suppression enabled or disabled, and whether the stack trace is writable.
     *
     * @param message            the detail message.
     * @param cause              the cause of the exception.
     * @param enableSuppression  whether suppression is enabled or disabled.
     * @param writableStackTrace whether the stack trace should be writable.
     */
    public EmployeeNotFoundException(String message, Throwable cause, boolean enableSuppression,
                                     boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }

    /**
     * Constructs a new exception with no detail message or cause.
     */
    public EmployeeNotFoundException() {
    }
}