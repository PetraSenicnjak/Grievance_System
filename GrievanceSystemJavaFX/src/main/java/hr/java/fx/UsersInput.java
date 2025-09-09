package hr.java.fx;

import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

/**
 * Application for capturing user input to store usernames and hashed passwords.
 * The user's password is hashed using the BCrypt algorithm and stored along
 * with the username in a file.
 */
public class UsersInput {

    private static final Logger log = LoggerFactory.getLogger(UsersInput.class);

    /**
     * The main method serving as the entry point of the application.
     * It prompts the user to enter a username and password, hashes the password,
     * and saves the username and hashed password to a text file.
     *
     * @param args Command-line arguments (not used).
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        log.info("Enter username: ");
        String user = scanner.nextLine();

        log.info("Enter password: ");
        String password = scanner.nextLine();

        String hashPassword = BCrypt.hashpw(password, BCrypt.gensalt());

        try (FileWriter writer = new FileWriter("dat/users.txt", true)) {
            writer.write(user + ":" + hashPassword + "\n");
            log.info("User added!");
        } catch (IOException e) {
            log.error("Error while writing to file");
        }
    }
}

