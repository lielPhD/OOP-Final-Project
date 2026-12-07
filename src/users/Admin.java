package users;

public class Admin extends User {
    public static final int ACCESS_LEVEL = 1;

    public Admin() {}


    public Admin(String id, String username, String email, String password) {
        super(id, username, email, password, ACCESS_LEVEL);
    }
}
