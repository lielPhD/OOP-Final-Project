package controller;

import dbinterfaces.EquipmentRepository;
import dbinterfaces.ReportRepository;
import dbinterfaces.UserRepository;
import equipments.Equipment;
import equipments.Camera;
import equipments.HDMI;
import equipments.Keyboard;
import equipments.Laptop;
import equipments.Projector;
import equipments.Speaker;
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
import java.util.concurrent.atomic.AtomicLong;

public class AppController {
    private final List<User> users = new ArrayList<>();
    private final List<Equipment> equipments = new ArrayList<>();
    private final List<Report> reports = new ArrayList<>();
    private final LogIn logIn;
    private final SignIn signIn;
    private final BorrowingService borrowingService;
    private final AtomicLong userIds = new AtomicLong();
    private User currentUser;

    private final UserRepository userRepository = new UserRepository();
    private final EquipmentRepository equipmentRepository = new EquipmentRepository();
    private final ReportRepository reportRepository = new ReportRepository();

    public AppController() throws IOException {
        users.add(new Admin("ADM-1", "sysadmin", "admin@school.edu", "admin123"));
        logIn = new LogIn(users);
        signIn = new SignIn(users);
        borrowingService = new BorrowingService(users, equipments, reports);
        seedWorkspace();
        seedWorkspaceFromJSON();
    }

    public User authenticate(String email, String password) {
        currentUser = logIn.authenticate(email, password);
        return currentUser;
    }

    public Student registerStudent(String username, String email, String password,
                                   String studentNumber, String program, int yearLevel) {
        return signIn.registerStudent(nextUserId("STU"), username, email, password,
                studentNumber, program, yearLevel);
    }

    public Faculty registerFaculty(String username, String email, String password,
                                   String staffId, String department, String college) {
        return signIn.registerFaculty(nextUserId("FAC"), username, email, password,
                staffId, department, college);
    }

    public Report borrow(String equipmentId, String purpose) {
        if (!(currentUser instanceof Borrower)) {
            throw new IllegalStateException("Only students and faculty members can borrow equipment.");
        }
        return borrowingService.borrow(currentUser.getId(), equipmentId, purpose);
    }

    public Report requestEquipment(String borrowerId, String equipmentId, String purpose) {
        if (!(currentUser instanceof Borrower)) {
            throw new IllegalStateException("Administrators cannot borrow equipment.");
        }
        if (!currentUser.getId().equals(borrowerId)) {
            throw new IllegalStateException("You can only borrow equipment for your own account.");
        }
        return borrowingService.borrow(borrowerId, equipmentId, purpose);
    }

    public Report issue(String reportId, LocalDate borrowDate, LocalDate dueDate) {
        return borrowingService.issue(currentUser, reportId, borrowDate, dueDate);
    }

    public boolean returnEquipment(String reportId) {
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
        return borrowingService.returnEquipment(reportId);
    }

    public void addEquipment(Equipment equipment) {
        requireAdmin();
        borrowingService.addEquipment(equipment);
    }

    public void addEquipment(Equipment equipment, String facultyId) {
        requireEquipmentManager(facultyId);
        borrowingService.addEquipment(equipment);
    }

    public boolean removeEquipment(String equipmentId) {
        requireAdmin();
        return borrowingService.removeEquipment(equipmentId);
    }

    public boolean removeEquipment(String equipmentId, String facultyId) {
        requireEquipmentManager(facultyId);
        return borrowingService.removeEquipment(equipmentId);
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

    public void logout() {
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
        return prefix + "-" + userIds.incrementAndGet();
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

    private void seedWorkspace() {
        Student oliver = new Student("STU-1001", "Oliver Chen", "oliver.chen@westfield.example",
                "demoPass123", 100, "STU-1001", "Grade 10", 10);
        Student amelia = new Student("STU-1002", "Amelia Davis", "amelia.davis@westfield.example",
                "demoPass123", 100, "STU-1002", "Grade 11", 11);
        Student noah = new Student("STU-1003", "Noah Johnson", "noah.johnson@westfield.example",
                "demoPass123", 100, "STU-1003", "Grade 9", 9);
        Student emma = new Student("STU-1004", "Emma Thompson", "emma.thompson@westfield.example",
                "demoPass123", 100, "STU-1004", "Grade 10", 10);
        Student liam = new Student("STU-1005", "Liam Martinez", "liam.martinez@westfield.example",
                "demoPass123", 100, "STU-1005", "Grade 12", 12);
        Student sophia = new Student("STU-1006", "Sophia Brown", "sophia.brown@westfield.example",
                "demoPass123", 100, "STU-1006", "Grade 8", 8);
        Faculty sarah = new Faculty("FAC-0021", "Sarah Williams", "sarah.williams@westfield.example",
                "demoPass123", 100, "FAC-0021", "Science", "STEM");
        Faculty james = new Faculty("FAC-0022", "James Wilson", "james.wilson@westfield.example",
                "demoPass123", 100, "FAC-0022", "Music", "Arts");
        users.addAll(List.of(oliver, amelia, noah, emma, liam, sophia, sarah, james));

        Equipment laptop = new Laptop("LAP-024", "Dell Latitude 5420", 5, 6, "Dell",
                Equipment.Status.AVAILABLE, Equipment.Condition.GOOD, Laptop.OperatingSystem.WINDOWS);
        Equipment camera = new Camera("CAM-012", "Canon EOS 2000D", 3, 3, "Canon",
                Equipment.Status.AVAILABLE, Equipment.Condition.GOOD, Camera.Type.DSLR);
        Equipment projector = new Projector("PRJ-008", "Epson EB-X49", 2, 2, "Epson",
                Equipment.Status.AVAILABLE, Equipment.Condition.GOOD, Projector.Connection.HDMI);
        Equipment speaker = new Speaker("AUD-006", "JBL portable speaker", 4, 4, "JBL",
                Equipment.Status.AVAILABLE, Equipment.Condition.GOOD, Speaker.PowerType.BATTERY);
        Equipment keyboard = new Keyboard("KBD-004", "Wireless keyboard", 2, 2, "Logitech",
                Equipment.Status.AVAILABLE, Equipment.Condition.GOOD, Keyboard.Connection.WIRED,
                Keyboard.Type.MEMBRANE);
        Equipment cables = new HDMI("HDMI-010", "HDMI cable 2m", 5, 5, "Belkin",
                Equipment.Status.AVAILABLE, Equipment.Condition.GOOD, HDMI.Version.V2_0, 2.0);
        equipments.addAll(List.of(laptop, camera, projector, speaker, keyboard, cables));

        addSeedLoan(oliver, camera, "Class presentation", LocalDate.now().minusDays(7), LocalDate.now().minusDays(2));
        addSeedLoan(sarah, projector, "Science lesson", LocalDate.now().minusDays(2), LocalDate.now().plusDays(1));
        addSeedLoan(sarah, laptop, "Coursework", LocalDate.now().minusDays(1), LocalDate.now());
        addSeedLoan(noah, speaker, "School event", LocalDate.now().minusDays(1), LocalDate.now());
        addSeedLoan(james, keyboard, "Music room", LocalDate.now(), LocalDate.now().plusDays(2));
        addSeedLoan(emma, cables, "Media class setup", LocalDate.now(), LocalDate.now().plusDays(7));
        borrowingService.seedLoan(amelia.getId(), speaker.getId(), "Debate club session",
                LocalDate.now().minusDays(10), LocalDate.now().minusDays(3), LocalDate.now().minusDays(4));
        borrowingService.seedLoan(liam.getId(), camera.getId(), "Yearbook photos",
                LocalDate.now().minusDays(12), LocalDate.now().minusDays(5), LocalDate.now().minusDays(3));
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
}
