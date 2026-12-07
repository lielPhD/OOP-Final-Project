package users;

public abstract class User {
    private String id;
    private String username;
    private String email;
    private String password;
    private int accessLevel;

    public User() {}
    public User(String id, String username, String email, String password, int accessLevel) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
        this.accessLevel = accessLevel;
    }

    public String getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public int getAccessLevel() { return accessLevel; }

    public void setUsername(String username) { this.username = username; }
    public void setEmail(String email) { this.email = email; }
    public void setPassword(String password) { this.password = password; }
}
