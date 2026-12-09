package services;

import users.Admin;
import users.Borrower;
import users.Faculty;
import users.Student;
import users.User;

import java.util.List;

public class SignIn {
    public static final int DEFAULT_CREDIT_SCORE = Borrower.MAX_CREDIT_SCORE;

    private List<User> users;

    public SignIn(List<User> users) {
        this.users = users;
    }

    public boolean emailExists(String email) {
        if (email == null) {
            return false;
        }
        String normalizedEmail = email.trim();
        return users.stream().anyMatch(user -> user.getEmail().equalsIgnoreCase(normalizedEmail));
    }

    public Student registerStudent(String id, String username, String email, String password,
                                   String studentNumber, String program, int yearLevel) {
        validateRegistration(id, username, email, password);
        requireText(studentNumber, "Student number");
        requireText(program, "Program");
        if (yearLevel < 1) {
            throw new IllegalArgumentException("Year level must be at least 1.");
        }
        Student student = new Student(id, username.trim(), email.trim(), password,
                DEFAULT_CREDIT_SCORE, studentNumber.trim(), program.trim(), yearLevel);
        users.add(student);
        return student;
    }

    public Faculty registerFaculty(String id, String username, String email, String password,
                                   String staffId, String department, String college) {
        validateRegistration(id, username, email, password);
        requireText(staffId, "Faculty ID");
        requireText(department, "Department");
        requireText(college, "College");
        Faculty faculty = new Faculty(id, username.trim(), email.trim(), password,
                DEFAULT_CREDIT_SCORE, staffId.trim(), department.trim(), college.trim());
        users.add(faculty);
        return faculty;
    }

    public Admin registerAdmin(User actor, String id, String username, String email, String password) {
        if (actor == null || actor.getAccessLevel() != Admin.ACCESS_LEVEL) {
            throw new IllegalArgumentException("Only an administrator can register another administrator.");
        }
        validateRegistration(id, username, email, password);
        Admin admin = new Admin(id, username.trim(), email.trim(), password);
        users.add(admin);
        return admin;
    }

    private void validateRegistration(String id, String username, String email, String password) {
        requireText(id, "User ID");
        requireText(username, "Name");
        requireText(email, "Email");
        requireText(password, "Password");
        if (users.stream().anyMatch(user -> id.trim().equalsIgnoreCase(user.getId()))) {
            throw new IllegalArgumentException("An account with that ID already exists.");
        }
        if (!email.trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("Enter a valid email address.");
        }
        if (emailExists(email)) {
            throw new IllegalArgumentException("An account with that email already exists.");
        }
    }

    private void requireText(String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " is required.");
        }
    }
}
