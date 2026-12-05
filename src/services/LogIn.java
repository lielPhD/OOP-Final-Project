package services;

import users.User;

import java.util.List;

public class LogIn {
    private List<User> users;

    public LogIn(List<User> users) {
        this.users = users;
    }

    public User authenticate(String email, String password) {
        // TODO: Find account by email and validate password
        return null;
    }

    public User findByEmail(String email) {
        // TODO: Search user list for matching email
        return null;
    }
}
