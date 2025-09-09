package hr.java.fx.company.exeption;

/**
 * Represents a runtime exception that is thrown when there is an issue accessing a repository.
 * <p>
 * This exception indicates that an operation involving a repository failed due to access-related problems.
 * </p>
 *
 * <p>
 * Provides constructors for custom messages, causes, and advanced configuration options.
 * </p>
 *
 */
public class RepositoryAccessExeption extends RuntimeException {

    /**
     * Constructs a new exception with the specified detail message.
     *
     * @param message the detail message.
     */
    public RepositoryAccessExeption(String message) {
        super(message);
    }

    /**
     * Constructs a new exception with the specified detail message and cause.
     *
     * @param message the detail message.
     * @param cause   the cause of the exception.
     */
    public RepositoryAccessExeption(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs a new exception with the specified cause.
     *
     * @param cause the cause of the exception.
     */
    public RepositoryAccessExeption(Throwable cause) {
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
    public RepositoryAccessExeption(String message, Throwable cause, boolean enableSuppression,
                                    boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }

    /**
     * Constructs a new exception with no detail message or cause.
     */
    public RepositoryAccessExeption() {
    }
}