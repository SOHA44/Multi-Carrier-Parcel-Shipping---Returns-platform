package Users;

public class Session {
    private static User current;
    public static void set(User user) {
        current = user;
    }
    public static User get() {
        return current;
    }
    public static void clear() {
        current = null;
    }
}
