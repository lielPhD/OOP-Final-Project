import equipments.Equipment;
import reports.Report;
import services.AuthPage;
import services.BorrowingService;
import users.Admin;
import users.User;

import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        List<User> users = new ArrayList<>();
        List<Equipment> equipments = new ArrayList<>();
        List<Report> reports = new ArrayList<>();

        // Hardcoded default admin account
        users.add(new Admin("ADM-1", "sysadmin", "admin@school.edu", "admin123"));

        BorrowingService borrowingService = new BorrowingService(users, equipments, reports);
        AuthPage authPage = new AuthPage(users);

        // TODO: Start authentication / main application loop
    }
}
