package controllers;

import models.User;
import services.UserService;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // User Registration
    public String register(String username, String passwordHash, String email, String role) {
        User newUser = new User();
        newUser.setUserId("U" + System.currentTimeMillis());
        newUser.setUsername(username);
        newUser.setPasswordHash(passwordHash);
        newUser.setEmail(email); // ✅ corrected field
        newUser.setRole(role);
        newUser.setStatus("PENDING");
        newUser.setForgotAttempts(0);
        newUser.setCreatedAt(new Timestamp(System.currentTimeMillis())); // ✅ set created_at

        boolean success = userService.registerUser(newUser);
        return success ? "SUCCESS: Registration submitted for approval."
                       : "ERROR: Registration failed.";
    }

 // In UserController
    public Optional<User> login(String username, String password) {
        return userService.login(username, password); // already returns Optional<User>
    }
    // User Logout
    public String logout(String userId) {
        boolean success = userService.logout(userId);
        return success ? "SUCCESS: User logged out."
                       : "ERROR: User not found or already logged out.";
    }

    // Admin Approves User
    public String approveUser(String userId) {
        return userService.approveUser(userId)
                ? "SUCCESS: User approved."
                : "ERROR: User not found.";
    }

    // Admin Rejects User
    public String rejectUser(String userId) {
        return userService.rejectUser(userId)
                ? "SUCCESS: User rejected."
                : "ERROR: User not found.";
    }

    // Admin Blocks User
    public String blockUser(String userId) {
        return userService.blockUser(userId)
                ? "SUCCESS: User blocked."
                : "ERROR: User not found.";
    }
    public String getRole(String userId) {
    	Optional<User> userOpt = userService.getUserById(userId);
    	if (userOpt.isPresent()) {
    	    User user = userOpt.get();
    	    return user.getRole();
    	}
    	return "UNKNOWN";
    }


    // Forgot Password Attempt
    public String forgotPassword(String userId) {
        userService.incrementForgotAttempts(userId);
        Optional<User> userOpt = userService.getUserById(userId);
        if (userOpt.isEmpty()) {
            return "ERROR: User not found.";
        }
        User user = userOpt.get();
        if (user.getForgotAttempts() > 3) {
            userService.blockUser(userId);
            return "ERROR: Account blocked due to too many attempts.";
        }
        return "SUCCESS: Password reset link sent to " + user.getEmail(); // ✅ corrected
    }
    public String getAllUsers() {
        List<User> users = userService.getAllUsers();
        StringBuilder sb = new StringBuilder();
        for (User u : users) {
            sb.append(u.getUserId()).append(",")
              .append(u.getUsername()).append(",")
              .append(u.getEmail()).append(",")
              .append(u.getRole()).append(",")
              .append(u.getStatus()).append("\n");
        }
        return sb.toString().trim();
    }
    public String deleteUser(String userId) {
        return userService.deleteUser(userId)
                ? "SUCCESS: User deleted."
                : "ERROR: User not found.";
    }

}
