package hr.java.fx.company.exeption;

/**
 * Represents a custom exception for validating email addresses.
 * <p>
 * This exception is thrown when an email address fails validation criteria.
 * </p>
 *
 * <p>
 * Provides constructors to include custom error messages, causes, and
 * additional options like suppression and stack trace write ability.
 * </p>
 *
 */
public class  EmailValidationExeption extends Exception {

    /**
     * Constructs a new exception with the specified detail message.
     *
     * @param message the detail message.
     */
    public EmailValidationExeption(String message) {
        super(message);
    }

    /**
     * Constructs a new exception with the specified detail message and cause.
     *
     * @param message the detail message.
     * @param cause   the cause of the exception.
     */
    public EmailValidationExeption(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs a new exception with the specified cause.
     *
     * @param cause the cause of the exception.
     */
    public EmailValidationExeption(Throwable cause) {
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
    public EmailValidationExeption(String message, Throwable cause, boolean enableSuppression,
                                   boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }

    /**
     * Constructs a new exception with no detail message or cause.
     */
    public EmailValidationExeption() {
    }
}