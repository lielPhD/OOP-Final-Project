package dbinterfaces;

import users.Admin;
import users.Faculty;
import users.Student;
import users.User;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserRepository extends JsonRepository {
    private static final String ADMINS_FILE = "admin.json";
    private static final String FACULTIES_FILE = "faculty.json";
    private static final String STUDENTS_FILE = "student.json";

    private final List<Admin> admins;
    private final List<Faculty> faculties;
    private final List<Student> students;

    public UserRepository() throws IOException {
        this.admins = load(ADMINS_FILE, Admin.class);
        this.faculties = load(FACULTIES_FILE, Faculty.class);
        this.students = load(STUDENTS_FILE, Student.class);
    }

    // ---------- reading ----------
    public List<Admin> getAdmins() { return new ArrayList<>(admins); }
    public List<Faculty> getFaculties() { return new ArrayList<>(faculties); }
    public List<Student> getStudents() { return new ArrayList<>(students); }
    private List<User> allUsers() {
        List<User> all = new ArrayList<>();
        all.addAll(admins);
        all.addAll(faculties);
        all.addAll(students);
        return all;
    }

    public Optional<User> findById(String id) {
        return allUsers().stream().filter(u -> u.getId().equals(id)).findFirst();
    }

    public Optional<User> findByUsername(String username) {
        return allUsers().stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username))
                .findFirst();
    }

    // ---------- adding (id must be unique across all three files) ----------
    public void addAdmin(Admin admin) throws IOException {
        checkUnique(admin);
        admins.add(admin);
        save(ADMINS_FILE, admins);
    }

    public void addFaculty(Faculty faculty) throws IOException {
        checkUnique(faculty);
        faculties.add(faculty);
        save(FACULTIES_FILE, faculties);
    }

    public void addStudent(Student student) throws IOException {
        checkUnique(student);
        students.add(student);
        save(STUDENTS_FILE, students);
    }

    private void checkUnique(User user) {
        if (findById(user.getId()).isPresent())
            throw new IllegalArgumentException("User id already exists: " + user.getId());
    }

    // ---------- persisting changes ----------
    // call after modifying an existing object (e.g. a student's credit)
    public void saveAdmins() throws IOException { save(ADMINS_FILE, admins); }
    public void saveFaculties() throws IOException { save(FACULTIES_FILE, faculties); }
    public void saveStudents() throws IOException { save(STUDENTS_FILE, students); }
    public void saveAdmins(List<Admin> items) throws IOException { save(ADMINS_FILE, items); }
    public void saveFaculties(List<Faculty> items) throws IOException { save(FACULTIES_FILE, items); }
    public void saveStudents(List<Student> items) throws IOException { save(STUDENTS_FILE, items); }

    public boolean delete(String id) throws IOException {
        if (admins.removeIf(u -> u.getId().equals(id))) { save(ADMINS_FILE, admins); return true; }
        if (faculties.removeIf(u -> u.getId().equals(id))) { save(FACULTIES_FILE, faculties); return true; }
        if (students.removeIf(u -> u.getId().equals(id))) { save(STUDENTS_FILE, students); return true; }
        return false;
    }
}