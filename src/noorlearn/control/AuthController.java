package noorlearn.control;

import noorlearn.data.DataStore;
import noorlearn.model.User;
import noorlearn.security.PasswordHasher;

import java.util.Optional;

/**
 * Control (manager) class for the Register Account (UC-01) and
 * Login (UC-02) use cases. It validates the input, talks to the
 * DataStore, and returns a small Result object that the web
 * layer turns into a page. It contains no HTML code.
 */
public class AuthController {

    /** Outcome of a register/login attempt. */
    public record Result(boolean success, String message, User user) {
        static Result ok(String message, User user) {
            return new Result(true, message, user);
        }
        static Result fail(String message) {
            return new Result(false, message, null);
        }
    }

    private final DataStore store;

    public AuthController(DataStore store) {
        this.store = store;
    }

    /** UC-01 Register Account. */
    public Result register(String fullName, String email, String password,
                           String confirmPassword, String roleText) {
        if (fullName == null || fullName.trim().length() < 3) {
            return Result.fail("Please enter your full name (at least 3 characters).");
        }
        if (!isValidEmail(email)) {
            return Result.fail("Please enter a valid email address.");
        }
        if (password == null || password.length() < 8) {
            return Result.fail("Password must be at least 8 characters long.");
        }
        if (!password.equals(confirmPassword)) {
            return Result.fail("Password and confirmation do not match.");
        }
        if (store.findUserByEmail(email).isPresent()) {
            return Result.fail("This email is already registered. Please log in.");
        }
        User.Role role = "INSTRUCTOR".equalsIgnoreCase(roleText)
                ? User.Role.INSTRUCTOR : User.Role.STUDENT;
        String salt = PasswordHasher.generateSalt();
        String hash = PasswordHasher.hash(password, salt);
        User user = store.addUser(fullName.trim(), email, hash, salt, role);
        return Result.ok("Account created successfully. Welcome, "
                + user.getFullName() + "!", user);
    }

    /** UC-02 Login. */
    public Result login(String email, String password) {
        if (!isValidEmail(email) || password == null || password.isEmpty()) {
            return Result.fail("Please enter your email and password.");
        }
        Optional<User> found = store.findUserByEmail(email);
        if (found.isEmpty()) {
            return Result.fail("Invalid email or password.");
        }
        User user = found.get();
        if (!PasswordHasher.verify(password, user.getSalt(), user.getPasswordHash())) {
            return Result.fail("Invalid email or password.");
        }
        return Result.ok("Welcome back, " + user.getFullName() + "!", user);
    }

    /** Simple, dependency-free email format check. */
    static boolean isValidEmail(String email) {
        if (email == null) {
            return false;
        }
        String e = email.trim();
        int at = e.indexOf('@');
        return at > 0 && at == e.lastIndexOf('@')
                && e.indexOf('.', at) > at + 1
                && !e.contains(" ") && !e.contains("|");
    }
}
