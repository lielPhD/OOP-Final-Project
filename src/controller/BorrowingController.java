package controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import reports.Report;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Locale;
import java.util.stream.Collectors;

public class BorrowingController {
    private final AppController appController;
    private final boolean history;
    private ObservableList<Report> reportItems;
    private FilteredList<Report> filteredReports;
    private String selectedStatus;

    @FXML private TextField searchField;
    @FXML private ComboBox<String> borrowerFilter;
    @FXML private ComboBox<String> statusFilter;
    @FXML private TableView<Report> borrowingTable;
    @FXML private TableColumn<Report, String> loanBorrower;
    @FXML private TableColumn<Report, String> loanEquipment;
    @FXML private TableColumn<Report, String> loanId;
    @FXML private TableColumn<Report, String> loanBorrowed;
    @FXML private TableColumn<Report, String> loanDue;
    @FXML private TableColumn<Report, String> loanStatus;
    @FXML private TableColumn<Report, String> loanAction;
    @FXML private Label currentTab;
    @FXML private Label pageTitle;
    @FXML private Label pageSubtitle;
    @FXML private Label dueTodayTab;
    @FXML private Label overdueTab;
    @FXML private Label borrowingSummary;
    @FXML private Label borrowingFooter;
    @FXML private Label asOfDate;
    @FXML private javafx.scene.control.Button newBorrowingButton;

    public BorrowingController() throws IOException {
        this(new AppController(), false);
    }

    public BorrowingController(AppController appController, boolean history) {
        this.appController = appController;
        this.history = history;
        this.selectedStatus = history ? "All history" : "Current loans";
    }

    @FXML
    private void initialize() {
        boolean admin = appController.isAdmin();
        borrowingTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        if (history) {
            pageTitle.setText("Borrowing history");
            pageSubtitle.setText("Review equipment loans and returns across the school.");
        }
        newBorrowingButton.setVisible(!admin);
        newBorrowingButton.setManaged(!admin);

        WorkspaceUi.stringColumn(loanBorrower, report -> borrowerName(report.getBorrowerId())
                + "\n" + borrowerDetails(report.getBorrowerId()));
        WorkspaceUi.stringColumn(loanEquipment, report -> equipmentName(report.getEquipmentId())
                + "\n" + report.getEquipmentId());
        WorkspaceUi.stringColumn(loanId, Report::getReportId);
        WorkspaceUi.stringColumn(loanBorrowed, report -> WorkspaceUi.date(report.getBorrowDate()));
        WorkspaceUi.stringColumn(loanDue, report -> WorkspaceUi.date(report.getDueDate()));
        WorkspaceUi.stringColumn(loanStatus, report -> report.getReturnDate() == null
                ? WorkspaceUi.loanStatus(report) : "Returned");
        WorkspaceUi.statusColumn(loanStatus);

        if (history) {
            loanAction.setText("Returned on");
            WorkspaceUi.stringColumn(loanAction, report -> WorkspaceUi.date(report.getReturnDate()));
            loanAction.setVisible(true);
            currentTab.setText("All history");
        } else if (admin) {
            loanAction.setVisible(false);
        } else {
            loanAction.setVisible(true);
            loanAction.setCellFactory(WorkspaceUi.buttonCell("", this::actionLabel, this::performAction));
        }

        borrowerFilter.getItems().add("All borrowers");
        borrowerFilter.getItems().addAll(appController.getUsers().stream()
                .filter(user -> user instanceof users.Borrower)
                .map(user -> user.getUsername()).sorted().collect(Collectors.toList()));
        borrowerFilter.setValue("All borrowers");
        statusFilter.getItems().addAll("All statuses", "Borrowed", "Due today", "Overdue", "Returned");
        statusFilter.setValue("All statuses");
        reportItems = FXCollections.observableArrayList(appController.getReports());
        filteredReports = new FilteredList<>(reportItems);
        borrowingTable.setItems(filteredReports);
        borrowingTable.setPlaceholder(new Label("No borrowing records match these filters."));
        searchField.textProperty().addListener((observable, oldValue, newValue) -> refreshFilter());
        borrowerFilter.valueProperty().addListener((observable, oldValue, newValue) -> refreshFilter());
        statusFilter.valueProperty().addListener((observable, oldValue, newValue) -> refreshFilter());
        asOfDate.setText("As of " + WorkspaceUi.date(LocalDate.now()));
        refreshFilter();
    }

    @FXML private void showCurrent() {
        selectedStatus = history ? "All history" : "Current loans";
        updateTabStyle(currentTab);
        refreshFilter();
    }
    @FXML private void showDueToday() { selectedStatus = "Due today"; updateTabStyle(dueTodayTab); refreshFilter(); }
    @FXML private void showOverdue() { selectedStatus = "Overdue"; updateTabStyle(overdueTab); refreshFilter(); }

    @FXML
    private void newBorrowing() {
        if (appController.isAdmin()) {
            return;
        }
        if (WorkspaceDialogs.newBorrowing(appController, borrowingTable)) {
            reportItems.setAll(appController.getReports());
            refreshFilter();
        }
    }

    private void performAction(Report report) {
        try {
            if (appController.isAdmin()) {
                WorkspaceDialogs.error(borrowingTable, "Administrators cannot return equipment.");
                return;
            }
            if (report.getReturnDate() == null) {
                appController.returnEquipment(report.getReportId());
                WorkspaceDialogs.information(borrowingTable, "Return equipment", "Return successful.");
            }
            refreshFilter();
            borrowingTable.refresh();
        } catch (IllegalArgumentException | IllegalStateException exception) {
            WorkspaceDialogs.error(borrowingTable, exception.getMessage());
        } catch (IOException exception) {
            WorkspaceDialogs.error(borrowingTable, "Return was recorded but could not be saved: "
                    + exception.getMessage());
        }
    }

    private String actionLabel(Report report) {
        return report.getReturnDate() != null ? "Returned" : "Record return";
    }

    private void refreshFilter() {
        if (filteredReports == null) {
            return;
        }
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase(Locale.ROOT);
        String borrower = borrowerFilter.getValue();
        String status = statusFilter.getValue();
        filteredReports.setPredicate(report -> {
            String reportStatus = report.getReturnDate() == null
                    ? WorkspaceUi.loanStatus(report) : "Returned";
            boolean includedByPage = history || report.getReturnDate() == null;
            boolean matchesQuery = query.isEmpty()
                    || borrowerName(report.getBorrowerId()).toLowerCase(Locale.ROOT).contains(query)
                    || equipmentName(report.getEquipmentId()).toLowerCase(Locale.ROOT).contains(query)
                    || report.getReportId().toLowerCase(Locale.ROOT).contains(query);
            boolean matchesBorrower = borrower == null || "All borrowers".equals(borrower)
                    || borrower.equals(borrowerName(report.getBorrowerId()));
            boolean matchesStatus = status == null || "All statuses".equals(status) || status.equals(reportStatus);
            boolean matchesTab = "All history".equals(selectedStatus)
                    || "Current loans".equals(selectedStatus) && report.getReturnDate() == null
                    || selectedStatus.equals(reportStatus);
            return includedByPage && matchesQuery && matchesBorrower && matchesStatus && matchesTab;
        });
        long active = appController.getReports().stream()
                .filter(report -> report.getReturnDate() == null && report.getBorrowDate() != null).count();
        long dueToday = appController.getReports().stream()
                .filter(report -> report.getReturnDate() == null && "Due today".equals(WorkspaceUi.loanStatus(report)))
                .count();
        long overdue = appController.getReports().stream()
                .filter(report -> report.getReturnDate() == null && "Overdue".equals(WorkspaceUi.loanStatus(report)))
                .count();
        currentTab.setText(history ? "All history   " + appController.getReports().size() : "Current loans   " + active);
        dueTodayTab.setText("Due today   " + dueToday);
        overdueTab.setText("Overdue   " + overdue);
        borrowingSummary.setText(history ? appController.getReports().size() + " total records"
                : active + " current loans");
        borrowingFooter.setText("Showing " + filteredReports.size()
                + (history ? " borrowing records" : " current loans"));
    }

    private String borrowerName(String id) {
        return appController.getUsers().stream().filter(user -> user.getId().equals(id))
                .map(user -> user.getUsername()).findFirst().orElse("Borrower removed");
    }

    private String borrowerDetails(String id) {
        return appController.getUsers().stream().filter(user -> user.getId().equals(id))
                .map(WorkspaceUi::userDetails).findFirst().orElse("");
    }

    private String equipmentName(String id) {
        return appController.getEquipments().stream().filter(item -> item.getId().equals(id))
                .map(item -> item.getName()).findFirst().orElse("Equipment removed");
    }

    private void updateTabStyle(Label selected) {
        for (Label tab : new Label[]{currentTab, dueTodayTab, overdueTab}) {
            tab.getStyleClass().removeAll("tab-selected", "tab-label");
            tab.getStyleClass().add(tab == selected ? "tab-selected" : "tab-label");
        }
    }
}
