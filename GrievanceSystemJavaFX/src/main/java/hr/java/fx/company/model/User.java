package hr.java.fx.company.model;

/**
 * Represents a singleton User class.
 * <p>
 * The {@code User} class is designed as a singleton, ensuring that only one instance exists during the
 * application's lifecycle.
 * A static final instance, {@code INSTANCE}, provides global access to the singleton user.
 * </p>
 */

public class User {

    public static final User INSTANCE = getInstance();
    private static User userInstance;

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    String value = "";

    private static User getInstance() {
        if (userInstance == null) {
            userInstance = new User();
        }
        return new User();
    }
}
