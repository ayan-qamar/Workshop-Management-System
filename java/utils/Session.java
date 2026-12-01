package utils;

import models.User;

// who is logged in right now
public final class Session {
    private static User user;

    private Session() {
    }

    public static void login(User u) { user = u; }
    public static void logout() { user = null; }
    public static User user() { return user; }
    public static boolean isAdmin() { return user != null && user.isAdmin(); }

    public static void requireAdmin() {
        if (!isAdmin()) {
            throw new AppException("Only the admin can do this.");
        }
    }
}
