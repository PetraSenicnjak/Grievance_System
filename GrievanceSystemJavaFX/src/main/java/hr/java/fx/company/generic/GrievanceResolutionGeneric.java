package hr.java.fx.company.generic;

/**
 * A generic class that represents a response, containing a result and
 * additional metadata such as a message or status.
 *
 * <p>This class is meant to be flexible and can be used in numerous contexts
 * within the application, such as handling user complaints or system responses.</p>
 *
 * @param <T> the type of the main response result
 * @param <U> the type of additional information
 */
public class GrievanceResolutionGeneric<T, U> {
    private final T resolver;
    private final U info;

    /**
     * Constructs a new response with the specified result and additional information.
     *
     * @param resolver the main result of the response
     * @param info   additional information, such as a message or status
     */
    public GrievanceResolutionGeneric(T resolver, U info) {
        this.resolver = resolver;
        this.info = info;
    }

    /**
     * Returns the result of the response.
     *
     * @return the result
     */
    public T getResolver() {
        return resolver;
    }

    /**
     * Returns the additional information.
     *
     * @return the additional information
     */
    public U getInfo() {
        return info;
    }

    @Override
    public String toString() {
        return "Resolution:\n" +
                "resolver: " + resolver.toString() +
                "\ninfo: " + info;
    }
}
