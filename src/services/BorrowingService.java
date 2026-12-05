package services;

import equipments.Equipment;
import reports.Report;
import users.User;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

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
        // TODO: Validate borrower access level, equipment availability (availableCount >= 1), and create Report
        return null;
    }

    public boolean returnEquipment(String reportId) {
        // TODO: Validate report has null returnDate, update equipment status/count, and adjust borrower credit (+2 / -5)
        return false;
    }

    public Report issue(User actor, String reportId, LocalDate borrowDate, LocalDate dueDate) {
        // TODO: Require Admin (accessLevel == 1), supply default dates if null, and update/return Report
        return null;
    }

    public void addEquipment(Equipment equipment) {
        // TODO: Add new equipment to equipments list
    }

    public boolean removeEquipment(String equipmentId) {
        // TODO: Remove equipment matching equipmentId from equipments list
        return false;
    }
}
