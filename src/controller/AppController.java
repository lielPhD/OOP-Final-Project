package controller;

import dbinterfaces.EquipmentRepository;
import dbinterfaces.ReportRepository;
import dbinterfaces.UserRepository;
import equipments.Equipment;
import equipments.Camera;
import equipments.ExtensionCord;
import equipments.HDMI;
import equipments.Keyboard;
import equipments.Laptop;
import equipments.LaptopCharger;
import equipments.Mouse;
import equipments.PhoneCharger;
import equipments.Projector;
import equipments.Speaker;
import equipments.VGA;
import javafx.fxml.FXMLLoader;
import reports.Report;
import services.BorrowingService;
import services.LogIn;
import services.SignIn;
import users.Admin;
import users.Borrower;
import users.Faculty;
import users.Student;
import users.User;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class AppController {
    private final List<User> users = new ArrayList<>();
    private final List<Equipment> equipments = new ArrayList<>();
    private final List<Report> reports = new ArrayList<>();
    private final LogIn logIn;
    private final SignIn signIn;
    private final BorrowingService borrowingService;
    private User currentUser;

    private final UserRepository userRepository = new UserRepository();
    private final EquipmentRepository equipmentRepository = new EquipmentRepository();
    private final ReportRepository reportRepository = new ReportRepository();

    public AppController() throws IOException {
//        users.add(new Admin("ADM-1", "sysadmin", "admin@school.edu", "admin123"));
        seedWorkspaceFromJSON();
        logIn = new LogIn(users);
        signIn = new SignIn(users);
        borrowingService = new BorrowingService(users, equipments, reports);
//        seedWorkspace();
    }

    public User authenticate(String email, String password) {
        currentUser = logIn.authenticate(email, password);
        return currentUser;
    }

    public Student registerStudent(String username, String email, String password,
                                   String studentNumber, String program, int yearLevel) throws IOException {
        Student student = signIn.registerStudent(nextUserId("STU"), username, email, password,
                studentNumber, program, yearLevel);
        saveState();
        return student;
    }

    public Faculty registerFaculty(String username, String email, String password,
                                   String staffId, String department, String college) throws IOException {
        Faculty faculty = signIn.registerFaculty(nextUserId("FAC"), username, email, password,
                staffId, department, college);
        saveState();
        return faculty;
    }

    public Report borrow(String equipmentId, String purpose) throws IOException {
        if (!(currentUser instanceof Borrower)) {
            throw new IllegalStateException("Only students and faculty members can borrow equipment.");
        }
        Report report = borrowingService.borrow(currentUser.getId(), equipmentId, purpose);
        saveState();
        return report;
    }

    public Report requestEquipment(String borrowerId, String equipmentId, String purpose) throws IOException {
        if (!(currentUser instanceof Borrower)) {
            throw new IllegalStateException("Administrators cannot borrow equipment.");
        }
        if (!currentUser.getId().equals(borrowerId)) {
            throw new IllegalStateException("You can only borrow equipment for your own account.");
        }
        Report report = borrowingService.borrow(borrowerId, equipmentId, purpose);
        saveState();
        return report;
    }

    public Report issue(String reportId, LocalDate borrowDate, LocalDate dueDate) throws IOException {
        Report report = borrowingService.issue(currentUser, reportId, borrowDate, dueDate);
        saveState();
        return report;
    }

    public boolean returnEquipment(String reportId) throws IOException {
        Report report = reports.stream()
                .filter(item -> item.getReportId().equals(reportId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Borrowing request not found: " + reportId));
        if (!(currentUser instanceof Borrower)) {
            throw new IllegalStateException("Only students and faculty members can return equipment.");
        }
        if (!currentUser.getId().equals(report.getBorrowerId())) {
            throw new IllegalStateException("You can only return your own loans.");
        }
        boolean returned = borrowingService.returnEquipment(reportId);
        if (returned) {
            saveState();
        }
        return returned;
    }

    public void addEquipment(Equipment equipment) throws IOException {
        requireAdmin();
        borrowingService.addEquipment(equipment);
        saveState();
    }

    public void addEquipment(Equipment equipment, String facultyId) throws IOException {
        requireEquipmentManager(facultyId);
        borrowingService.addEquipment(equipment);
        saveState();
    }

    public boolean removeEquipment(String equipmentId) throws IOException {
        requireAdmin();
        boolean removed = borrowingService.removeEquipment(equipmentId);
        if (removed) {
            saveState();
        }
        return removed;
    }

    public boolean removeEquipment(String equipmentId, String facultyId) throws IOException {
        requireEquipmentManager(facultyId);
        boolean removed = borrowingService.removeEquipment(equipmentId);
        if (removed) {
            saveState();
        }
        return removed;
    }

    public boolean removeBorrower(String borrowerId) throws IOException {
        requireAdmin();
        User borrower = users.stream()
                .filter(user -> user.getId().equals(borrowerId) && user instanceof Borrower)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Borrower not found: " + borrowerId));
        boolean hasOpenBorrowing = reports.stream()
                .anyMatch(report -> report.getBorrowerId().equals(borrowerId) && report.getReturnDate() == null);
        if (hasOpenBorrowing) {
            throw new IllegalStateException(
                    "This borrower has outstanding borrowing requests or loans. Close them before removing the account.");
        }
        users.remove(borrower);
        saveState();
        return true;
    }

    public boolean verifyFacultyId(String facultyId) {
        if (!(currentUser instanceof Faculty) || facultyId == null) {
            return false;
        }
        String entered = facultyId.trim();
        String registeredId = ((Faculty) currentUser).getStaffId();
        return !entered.isEmpty() && registeredId != null && entered.equals(registeredId.trim());
    }

    public boolean canManageEquipment() {
        return currentUser instanceof Admin || currentUser instanceof Faculty;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void logout() throws IOException {
        saveState();
        currentUser = null;
    }

    public boolean isAdmin() {
        return currentUser instanceof Admin;
    }

    public List<User> getUsers() {
        return Collections.unmodifiableList(users);
    }

    public List<Equipment> getEquipments() {
        return Collections.unmodifiableList(equipments);
    }

    public List<Report> getReports() {
        return Collections.unmodifiableList(reports);
    }

    private String nextUserId(String prefix) {
        String prefixWithSeparator = prefix + "-";
        long lastSequence = users.stream()
                .map(User::getId)
                .filter(id -> id != null && id.regionMatches(true, 0, prefixWithSeparator, 0,
                        prefixWithSeparator.length()))
                .map(id -> id.substring(prefixWithSeparator.length()))
                .filter(suffix -> suffix.matches("\\d+"))
                .mapToLong(Long::parseLong)
                .max()
                .orElse(0L);
        String candidate;
        do {
            candidate = String.format(Locale.ROOT, "%s-%04d", prefix, ++lastSequence);
        } while (userIdExists(candidate));
        return candidate;
    }

    private boolean userIdExists(String id) {
        return users.stream().anyMatch(user -> id.equalsIgnoreCase(user.getId()));
    }

    private void requireAdmin() {
        if (!(currentUser instanceof Admin)) {
            throw new IllegalStateException("Only an administrator can perform this action.");
        }
    }

    private void requireEquipmentManager(String facultyId) {
        if (currentUser instanceof Admin) {
            return;
        }
        if (currentUser instanceof Faculty) {
            if (!verifyFacultyId(facultyId)) {
                throw new IllegalArgumentException("Invalid Faculty ID. It must match the Faculty ID you signed up with.");
            }
            return;
        }
        throw new IllegalStateException("Only an administrator and faculty members can add or remove equipment.");
    }

    private void addSeedLoan(User borrower, Equipment equipment, String purpose,
                             LocalDate borrowDate, LocalDate dueDate) {
        borrowingService.seedLoan(borrower.getId(), equipment.getId(), purpose, borrowDate, dueDate, null);
    }

    private void seedWorkspaceFromJSON() throws IOException {
        users.addAll(userRepository.getAdmins());
        users.addAll(userRepository.getFaculties());
        users.addAll(userRepository.getStudents());

        equipments.addAll(equipmentRepository.loadCameras());
        equipments.addAll(equipmentRepository.loadExtensionCords());
        equipments.addAll(equipmentRepository.loadHDMIs());
        equipments.addAll(equipmentRepository.loadKeyboards());
        equipments.addAll(equipmentRepository.loadLaptops());
        equipments.addAll(equipmentRepository.loadLaptopChargers());
        equipments.addAll(equipmentRepository.loadMouse());
        equipments.addAll(equipmentRepository.loadPhoneChargers());
        equipments.addAll(equipmentRepository.loadProjectors());
        equipments.addAll(equipmentRepository.loadSpeakers());
        equipments.addAll(equipmentRepository.loadVGAs());

        reports.addAll(reportRepository.findAll());
    }

    private void saveState() throws IOException {
        saveUsers();
        saveEquipments();
        saveReports();
    }

    private void saveUsers() throws IOException {
        userRepository.saveAdmins(usersOf(Admin.class));
        userRepository.saveFaculties(usersOf(Faculty.class));
        userRepository.saveStudents(usersOf(Student.class));
    }

    private void saveEquipments() throws IOException {
        saveState(equipmentRepository);
    }

    private void saveState(EquipmentRepository repository) throws IOException {
        repository.saveCameras(equipmentsOf(Camera.class));
        repository.saveExtensionCords(equipmentsOf(ExtensionCord.class));
        repository.saveHDMIs(equipmentsOf(HDMI.class));
        repository.saveKeyboards(equipmentsOf(Keyboard.class));
        repository.saveLaptops(equipmentsOf(Laptop.class));
        repository.saveLaptopChargers(equipmentsOf(LaptopCharger.class));
        repository.saveMouse(equipmentsOf(Mouse.class));
        repository.savePhoneChargers(equipmentsOf(PhoneCharger.class));
        repository.saveProjectors(equipmentsOf(Projector.class));
        repository.saveSpeakers(equipmentsOf(Speaker.class));
        repository.saveVGAs(equipmentsOf(VGA.class));
    }

    private void saveReports() throws IOException {
        reportRepository.saveAll(reports);
    }

    private <T extends User> List<T> usersOf(Class<T> type) {
        return users.stream()
                .filter(type::isInstance)
                .map(type::cast)
                .toList();
    }

    private <T extends Equipment> List<T> equipmentsOf(Class<T> type) {
        return equipments.stream()
                .filter(type::isInstance)
                .map(type::cast)
                .toList();
    }
}
