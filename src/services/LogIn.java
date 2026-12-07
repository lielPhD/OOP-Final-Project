package services;

import users.User;

import java.util.List;

public class LogIn {
    private List<User> users;

    public LogIn(List<User> users) {
        this.users = users;
    }

    public User authenticate(String email, String password) {
        if (email == null || password == null) {
            return null;
        }
        User user = findByEmail(email);
        return user != null && user.getPassword().equals(password) ? user : null;
    }

    public User findByEmail(String email) {
        if (email == null) {
            return null;
        }
        String normalizedEmail = email.trim();
        for (User user : users) {
            if (user.getEmail().equalsIgnoreCase(normalizedEmail)) {
                return user;
            }
        }
        return null;
    }
}
