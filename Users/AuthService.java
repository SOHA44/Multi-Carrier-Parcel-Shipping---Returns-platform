
package Users;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

public class AuthService {

    private final UserDAO userDAO = new UserDAO();

    public String register(String fullName, String email, String password, UserRole role) {

        if (role != UserRole.MERCHANT && role != UserRole.CUSTOMER) {
            return "You cannot register with this role.";
        }

        return createAccount(fullName, email, password, role);
    }

    private String createAccount(String fullName, String email, String password, UserRole role) {

        if (fullName == null || fullName.trim().length() < 3)
            return "Name must contain at least 3 characters.";

        if (email == null || !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))
            return "Invalid email address.";

        if (password == null || password.length() < 8)
            return "Password must be at least 8 characters.";

        if (userDAO.emailExists(email.trim().toLowerCase()))
            return "Email already exists.";

        try {
            String hash = hashPassword(password);

            userDAO.saveUser(new User( fullName.trim(), email.trim().toLowerCase(), hash, role));

            return "Registration successful!";

        } catch (Exception e) {
            return "Registration failed.";
        }
    }



    public User login(String email, String password) {

        if (email == null || password == null ||
                email.isBlank() || password.isBlank()) {
            return null;
        }

        User user = userDAO.findByEmail(email.trim().toLowerCase());

        if (user == null) {
            return null;
        }

        String enteredHash = hashPassword(password);

        if (!enteredHash.equals(user.getPasswordHash())) {
            return null;
        }


        return user;
    }


    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hashedBytes = digest.digest(
                    password.getBytes(StandardCharsets.UTF_8)
            );

            return Base64.getEncoder().encodeToString(hashedBytes);

        } catch (Exception e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }

    public String createStaff(User currentUser, String fullName, String email, String password, UserRole role) {

        if (!PermissionService.can(currentUser, UserPermission.MANAGE_USERS)) {
            return "Not allowed.";
        }

        if (role != UserRole.DISPATCH_STAFF &&
                role != UserRole.ADMIN) {
            return "Invalid staff role.";
        }

        return createAccount(fullName, email, password, role);
    }


    public void seedAdmin() {

        String email = "admin@gmail.com";

        if (userDAO.emailExists(email)) {
            System.out.println("Admin already exists!");
            return;
        }

        String result = createAccount("System Admin", email, "Admin@123", UserRole.ADMIN);

        System.out.println(result);
    }

    public String updateName(User user, String newName) {

        if (user == null)
            return "No user logged in.";

        if (newName == null || newName.trim().length() < 3)
            return "Name must contain at least 3 characters.";

        userDAO.updateName(user.getId(), newName.trim());
        user.setFullName(newName.trim());

        return "Name updated successfully!";
    }

    public String updateEmail(User user, String newEmail, String currentPassword) {

        if (user == null) return "No user logged in.";

        if (newEmail == null || !newEmail.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))
            return "Invalid email address.";

        if (!hashPassword(currentPassword).equals(user.getPasswordHash()))
            return "Current password is incorrect.";

        String email = newEmail.trim().toLowerCase();

        if (email.equals(user.getEmail()) && userDAO.emailExists(email))
            return "Email already exists.";

        userDAO.updateEmail(user.getId(), email);
        user.setEmail(email);

        return "Email updated successfully!";
    }

    public String updatePassword(User user, String currentPassword, String newPassword) {

        if (user == null)
            return "No user logged in.";

        if (!hashPassword(currentPassword).equals(user.getPasswordHash()))
            return "Current password is incorrect.";

        if (newPassword == null || newPassword.length() < 8)
            return "New password must be at least 8 characters.";

        String hash = hashPassword(newPassword);

        userDAO.updatePassword(user.getId(), hash);
        user.setPasswordHash(hash);

        return "Password updated successfully!";
    }

}
