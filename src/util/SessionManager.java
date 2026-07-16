package util;
import model.User;

public class SessionManager {
    private static User currentUser = null;
    public static void setCurrentUser(User u) { currentUser = u; }
    public static User getCurrentUser() { return currentUser; }
    public static void logout() { currentUser = null; }
    public static boolean isLoggedIn() { return currentUser != null; }
    public static boolean isPemilik() { return currentUser != null && "pemilik".equals(currentUser.getRole()); }
    public static boolean isKasir() { return currentUser != null && "kasir".equals(currentUser.getRole()); }
    public static boolean isGudang() { return currentUser != null && "gudang".equals(currentUser.getRole()); }
}