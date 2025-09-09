package hr.java.fx.controller.utils;

import hr.java.fx.company.exeption.EmailValidationExeption;

/**
 * Utility class for input validation, providing methods to validate user inputs such as email addresses.
 * This class is designed to be used statically and cannot be instantiated.
 */
public class InputValidatorUtils {

    /**
     * Validates the format of the provided email address.
     *
     * @param  email                   The email address to validate.
     * @throws EmailValidationExeption if the provided email does not match a valid email format.
     *                                 The expected format is "local-part@domain.com"
     *                                 where "local-part" is alphanumeric and "domain" supports subdomains.
     */
    public static void isValidEmail(String email) throws EmailValidationExeption {
        if (email == null || email.isBlank() ||
                !email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$")) {
            throw new EmailValidationExeption("Email " + email + " is not valid");
        }
    }

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private InputValidatorUtils() {}
}
