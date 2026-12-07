package services;

import equipments.Equipment;
import reports.Report;
import users.Admin;
import users.Borrower;
import users.User;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BorrowingService {
    private List<User> users;
    private List<Equipment> equipments;
    private List<Report> reports;

    public BorrowingService() {
        this.users = new ArrayList<>();
        this.equipments = new ArrayList<>();
        this.reports = new ArrayList<>();
    }

    public BorrowingService(List<User> users, List<Equipment> equipments, List<Report> reports) {
        this.users = users;
        this.equipments = equipments;
        this.reports = reports;
    }

    public List<User> getUsers() { return users; }
    public List<Equipment> getEquipments() { return equipments; }
    public List<Report> getReports() { return reports; }

    public Report borrow(String borrowerId, String equipmentId, String purpose) {
        User user = findUser(borrowerId);
        Equipment equipment = findEquipment(equipmentId);
        if (!(user instanceof Borrower)) {
            throw new IllegalArgumentException("A borrower account is required to borrow equipment.");
        }
        if (equipment.getAccessLevel() < user.getAccessLevel()) {
            throw new IllegalArgumentException("Your account is not allowed to borrow this equipment.");
        }
        if (equipment.getAvailableCount() < 1) {
            throw new IllegalArgumentException("This equipment is currently unavailable.");
        }
        if (purpose == null || purpose.trim().isEmpty()) {
            throw new IllegalArgumentException("A borrowing purpose is required.");
        }
        Borrower borrower = (Borrower) user;
        LocalDate borrowDate = LocalDate.now();
        LocalDate dueDate = borrowDate.plusDays(borrower.getMaxBorrowDays());
        Report report = new Report("R-" + UUID.randomUUID(), borrowerId, equipmentId, purpose.trim());
        report.setBorrowDate(borrowDate);
        report.setDueDate(dueDate);
        equipment.decreaseAvailable();
        if (equipment.getAvailableCount() == 0) {
            equipment.setStatus(Equipment.Status.BORROWED);
        }
        reports.add(report);
        return report;
    }

    public Report seedLoan(String borrowerId, String equipmentId, String purpose,
                           LocalDate borrowDate, LocalDate dueDate, LocalDate returnDate) {
        findUser(borrowerId);
        Equipment equipment = findEquipment(equipmentId);
        Report report = new Report("R-" + UUID.randomUUID(), borrowerId, equipmentId, purpose.trim());
        report.setBorrowDate(borrowDate);
        report.setDueDate(dueDate);
        report.setReturnDate(returnDate);
        if (returnDate == null && borrowDate != null) {
            equipment.decreaseAvailable();
            if (equipment.getAvailableCount() == 0) {
                equipment.setStatus(Equipment.Status.BORROWED);
            }
        }
        reports.add(report);
        return report;
    }

    public boolean returnEquipment(String reportId) {
        Report report = findReport(reportId);
        if (report.getBorrowDate() == null || report.getReturnDate() != null) {
            throw new IllegalArgumentException("This report is not an active equipment loan.");
        }
        Equipment equipment = findEquipment(report.getEquipmentId());
        User user = findUser(report.getBorrowerId());
        if (!(user instanceof Borrower)) {
            throw new IllegalStateException("The loan's borrower account is missing or invalid.");
        }

        LocalDate returnDate = LocalDate.now();
        report.setReturnDate(returnDate);
        equipment.increaseAvailable();
        equipment.setStatus(equipment.getAvailableCount() == equipment.getTotalCount()
                ? Equipment.Status.AVAILABLE : Equipment.Status.BORROWED);
        Borrower borrower = (Borrower) user;
        if (report.getDueDate() == null || !returnDate.isAfter(report.getDueDate())) {
            borrower.addCredit(2);
        } else {
            borrower.deductCredit(5);
        }
        return true;
    }

    public Report issue(User actor, String reportId, LocalDate borrowDate, LocalDate dueDate) {
        if (actor == null || actor.getAccessLevel() != Admin.ACCESS_LEVEL) {
            throw new IllegalArgumentException("Only an administrator can issue equipment.");
        }
        Report report = findReport(reportId);
        if (report.getBorrowDate() != null || report.getReturnDate() != null) {
            throw new IllegalArgumentException("This borrowing request has already been issued or returned.");
        }
        User user = findUser(report.getBorrowerId());
        if (!(user instanceof Borrower)) {
            throw new IllegalStateException("The request's borrower account is missing or invalid.");
        }
        Borrower borrower = (Borrower) user;
        Equipment equipment = findEquipment(report.getEquipmentId());
        if (equipment.getAvailableCount() < 1) {
            throw new IllegalArgumentException("This equipment is currently unavailable.");
        }

        LocalDate issuedOn = borrowDate == null ? LocalDate.now() : borrowDate;
        LocalDate dueOn = dueDate == null ? issuedOn.plusDays(borrower.getMaxBorrowDays()) : dueDate;
        if (dueOn.isBefore(issuedOn)) {
            throw new IllegalArgumentException("The due date cannot be before the issue date.");
        }
        if (dueOn.isAfter(issuedOn.plusDays(borrower.getMaxBorrowDays()))) {
            throw new IllegalArgumentException("The due date exceeds this borrower's allowed loan period.");
        }

        report.setBorrowDate(issuedOn);
        report.setDueDate(dueOn);
        equipment.decreaseAvailable();
        if (equipment.getAvailableCount() == 0) {
            equipment.setStatus(Equipment.Status.BORROWED);
        }
        return report;
    }

    public void addEquipment(Equipment equipment) {
        if (equipment == null || equipment.getId() == null || equipment.getId().trim().isEmpty()) {
            throw new IllegalArgumentException("Equipment and its ID are required.");
        }
        if (equipment.getAvailableCount() < 0
                || equipment.getTotalCount() < 1
                || equipment.getAvailableCount() > equipment.getTotalCount()) {
            throw new IllegalArgumentException("Equipment counts must satisfy 0 <= available <= total.");
        }
        if (equipments.stream().anyMatch(existing -> existing.getId().equalsIgnoreCase(equipment.getId()))) {
            throw new IllegalArgumentException("Equipment with this ID already exists.");
        }
        equipments.add(equipment);
    }

    public boolean removeEquipment(String equipmentId) {
        Equipment equipment = findEquipment(equipmentId);
        boolean hasOpenRequest = reports.stream().anyMatch(report ->
                report.getEquipmentId().equals(equipment.getId()) && report.getReturnDate() == null);
        if (hasOpenRequest || equipment.getAvailableCount() != equipment.getTotalCount()) {
            throw new IllegalArgumentException("Equipment with outstanding requests or loans cannot be removed.");
        }
        return equipments.remove(equipment);
    }

    private User findUser(String userId) {
        return users.stream().filter(user -> user.getId().equals(userId)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
    }

    private Equipment findEquipment(String equipmentId) {
        return equipments.stream().filter(item -> item.getId().equals(equipmentId)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Equipment not found: " + equipmentId));
    }

    private Report findReport(String reportId) {
        return reports.stream().filter(item -> item.getReportId().equals(reportId)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Borrowing request not found: " + reportId));
    }
}
