package services;

import users.Admin;
import users.Faculty;
import users.Student;
import users.User;

import java.util.List;

public class SignIn {
    public static final int DEFAULT_CREDIT_SCORE = 100;

    private List<User> users;

    public SignIn(List<User> users) {
        this.users = users;
    }

    public boolean emailExists(String email) {
        // TODO: Check if email already exists in users list
        return false;
    }

    public Student registerStudent(String id, String username, String email, String password,
                                   String studentNumber, String program, int yearLevel) {
        // TODO: Validate email uniqueness and add new Student with DEFAULT_CREDIT_SCORE
        return null;
    }

    public Faculty registerFaculty(String id, String username, String email, String password,
                                   String staffId, String department, String college) {
        // TODO: Validate email uniqueness and add new Faculty with DEFAULT_CREDIT_SCORE
        return null;
    }

    public Admin registerAdmin(User actor, String id, String username, String email, String password) {
        // TODO: Ensure actor is an Admin (accessLevel == 1), validate email, and add new Admin
        return null;
    }
}
