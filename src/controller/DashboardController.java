package controller;

import equipments.Equipment;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import reports.Report;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class DashboardController {
    private final AppController appController;
    private final Runnable openBorrowing;

    @FXML private Label currentDate;
    @FXML private Label pageSubtitle;
    @FXML private javafx.scene.control.Button newBorrowingButton;
    @FXML private Label totalEquipment;
    @FXML private Label availableEquipment;
    @FXML private Label activeLoans;
    @FXML private Label overdueLoans;
    @FXML private TableView<Report> activityTable;
    @FXML private TableColumn<Report, String> activityEquipment;
    @FXML private TableColumn<Report, String> activityBorrower;
    @FXML private TableColumn<Report, String> activityDue;
    @FXML private TableColumn<Report, String> activityStatus;
    @FXML private VBox availabilityRows;
    @FXML private Label availabilityFooter;
    @FXML private Label activityFooter;
    @FXML private Label noticeTitle;
    @FXML private Label noticeMessage;

    public DashboardController() throws IOException {
        this(new AppController(), () -> { });
    }

    public DashboardController(AppController appController, Runnable openBorrowing) {
        this.appController = appController;
        this.openBorrowing = openBorrowing;
    }

    @FXML
    private void initialize() {
        boolean canBorrow = !appController.isAdmin();
        activityTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        newBorrowingButton.setVisible(canBorrow);
        newBorrowingButton.setManaged(canBorrow);
        if (appController.getCurrentUser() != null) {
            pageSubtitle.setText("Welcome, " + appController.getCurrentUser().getUsername()
                    + "! Keep school equipment moving, without losing track.");
        }
        currentDate.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy")));
        WorkspaceUi.stringColumn(activityEquipment, report -> equipmentName(report.getEquipmentId()));
        WorkspaceUi.stringColumn(activityBorrower, report -> borrowerName(report.getBorrowerId()));
        WorkspaceUi.stringColumn(activityDue, report -> WorkspaceUi.date(report.getDueDate()));
        WorkspaceUi.stringColumn(activityStatus, WorkspaceUi::loanStatus);
        WorkspaceUi.statusColumn(activityStatus);
        refresh();
    }

    @FXML
    private void newBorrowing() {
        if (appController.isAdmin()) {
            return;
        }
        if (WorkspaceDialogs.newBorrowing(appController, activityTable)) {
            refresh();
        }
    }

    @FXML
    private void viewBorrowing() {
        openBorrowing.run();
    }

    private void refresh() {
        int total = appController.getEquipments().stream().mapToInt(Equipment::getTotalCount).sum();
        int available = appController.getEquipments().stream().mapToInt(Equipment::getAvailableCount).sum();
        List<Report> active = new ArrayList<>();
        for (Report report : appController.getReports()) {
            if (report.getReturnDate() == null && report.getBorrowDate() != null) {
                active.add(report);
            }
        }
        active.sort(Comparator.comparing(Report::getDueDate,
                Comparator.nullsLast(Comparator.naturalOrder())));
        long overdue = active.stream().filter(report -> "Overdue".equals(WorkspaceUi.loanStatus(report))).count();
        totalEquipment.setText(String.valueOf(total));
        availableEquipment.setText(String.valueOf(available));
        activeLoans.setText(String.valueOf(active.size()));
        overdueLoans.setText(String.valueOf(overdue));
        activityTable.setItems(FXCollections.observableArrayList(active.subList(0, Math.min(5, active.size()))));
        activityFooter.setText("Showing " + Math.min(5, active.size()) + " of " + active.size() + " active loans");
        noticeTitle.setText(overdue == 0 ? "Everything is on track" : overdue + " loan"
                + (overdue == 1 ? " needs" : "s need") + " a follow-up");
        noticeMessage.setText(overdue == 0
                ? "There are no overdue equipment loans right now."
                : "Review overdue items and follow up to keep equipment available.");

        Map<String, int[]> categories = new TreeMap<>();
        for (Equipment equipment : appController.getEquipments()) {
            int[] counts = categories.computeIfAbsent(WorkspaceUi.category(equipment), ignored -> new int[2]);
            counts[0] += equipment.getAvailableCount();
            counts[1] += equipment.getTotalCount();
        }
        availabilityRows.getChildren().clear();
        for (Map.Entry<String, int[]> category : categories.entrySet()) {
            int[] count = category.getValue();
            Label name = new Label(category.getKey());
            name.getStyleClass().add("availability-name");
            Label ratio = new Label(count[0] + " / " + count[1]);
            ratio.getStyleClass().add("availability-count");
            HBox heading = new HBox(name, ratio);
            HBox.setHgrow(ratio, javafx.scene.layout.Priority.ALWAYS);
            ratio.setMaxWidth(Double.MAX_VALUE);
            ratio.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);
            ProgressBar bar = new ProgressBar(count[1] == 0 ? 0 : (double) count[0] / count[1]);
            bar.setMaxWidth(Double.MAX_VALUE);
            bar.setPrefHeight(7);
            bar.getStyleClass().add("availability-bar");
            VBox row = new VBox(6, heading, bar);
            row.getStyleClass().add("availability-row");
            availabilityRows.getChildren().add(row);
        }
        availabilityFooter.setText(available + " items ready to borrow");
    }

    private String equipmentName(String id) {
        return appController.getEquipments().stream().filter(item -> item.getId().equals(id))
                .map(Equipment::getName).findFirst().orElse("Equipment removed");
    }

    private String borrowerName(String id) {
        return appController.getUsers().stream().filter(user -> user.getId().equals(id))
                .map(user -> user.getUsername()).findFirst().orElse("Borrower removed");
    }
}
