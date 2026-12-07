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
import users.Borrower;
import users.Faculty;
import users.Student;
import users.User;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BorrowersController {
    private final AppController appController;
    private ObservableList<User> borrowerItems;
    private FilteredList<User> filteredBorrowers;
    private String selectedType = "All";

    @FXML private TextField searchField;
    @FXML private ComboBox<String> categoryFilter;
    @FXML private TableView<User> borrowersTable;
    @FXML private TableColumn<User, String> borrowerName;
    @FXML private TableColumn<User, String> borrowerAge;
    @FXML private TableColumn<User, String> borrowerCategory;
    @FXML private TableColumn<User, String> borrowerEmail;
    @FXML private TableColumn<User, String> borrowerLoans;
    @FXML private TableColumn<User, String> borrowerAction;
    @FXML private Label allBorrowersTab;
    @FXML private Label studentsTab;
    @FXML private Label facultyTab;
    @FXML private Label borrowerSummary;
    @FXML private Label borrowerFooter;
    @FXML private javafx.scene.control.Button addBorrowerButton;

    public BorrowersController() throws IOException {
        this(new AppController());
    }

    public BorrowersController(AppController appController) {
        this.appController = appController;
    }

    @FXML
    private void initialize() {
        boolean admin = appController.isAdmin();
        WorkspaceUi.stringColumn(borrowerName, user -> user.getUsername() + "\n" + user.getId());
        WorkspaceUi.stringColumn(borrowerAge, WorkspaceUi::userDetails);
        WorkspaceUi.stringColumn(borrowerCategory, WorkspaceUi::userCategory);
        WorkspaceUi.statusColumn(borrowerCategory);
        WorkspaceUi.stringColumn(borrowerEmail, User::getEmail);
        WorkspaceUi.stringColumn(borrowerLoans, user -> String.valueOf(activeLoanCount(user)));
        borrowerAction.setCellFactory(WorkspaceUi.<User, String>buttonCell("View profile", null,
                user -> WorkspaceDialogs.profile(user, borrowersTable)));
        borrowerAction.setVisible(admin);
        addBorrowerButton.setVisible(admin);
        addBorrowerButton.setManaged(admin);

        categoryFilter.getItems().addAll("All categories", "Student", "Faculty member");
        categoryFilter.setValue("All categories");
        borrowerItems = FXCollections.observableArrayList(borrowers());
        filteredBorrowers = new FilteredList<>(borrowerItems);
        borrowersTable.setItems(filteredBorrowers);
        borrowersTable.setPlaceholder(new Label("No borrowers match these filters."));
        searchField.textProperty().addListener((observable, oldValue, newValue) -> refreshFilter());
        categoryFilter.valueProperty().addListener((observable, oldValue, newValue) -> refreshFilter());
        refreshFilter();
    }

    @FXML private void showAll() { selectedType = "All"; updateTabStyle(allBorrowersTab); refreshFilter(); }
    @FXML private void showStudents() { selectedType = "Student"; updateTabStyle(studentsTab); refreshFilter(); }
    @FXML private void showFaculty() { selectedType = "Faculty member"; updateTabStyle(facultyTab); refreshFilter(); }

    @FXML
    private void addBorrower() {
        if (!appController.isAdmin()) {
            return;
        }
        WorkspaceDialogs.addBorrower(appController, borrowersTable);
        borrowerItems.setAll(borrowers());
        refreshFilter();
    }

    private List<User> borrowers() {
        List<User> result = new ArrayList<>();
        for (User user : appController.getUsers()) {
            if (user instanceof Borrower) {
                result.add(user);
            }
        }
        return result;
    }

    private int activeLoanCount(User borrower) {
        return (int) appController.getReports().stream()
                .filter(report -> report.getBorrowerId().equals(borrower.getId())
                        && report.getBorrowDate() != null && report.getReturnDate() == null)
                .count();
    }

    private void refreshFilter() {
        if (filteredBorrowers == null) {
            return;
        }
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase(Locale.ROOT);
        String category = categoryFilter.getValue();
        filteredBorrowers.setPredicate(user -> {
            String type = WorkspaceUi.userCategory(user);
            boolean matchesSearch = query.isEmpty() || user.getUsername().toLowerCase(Locale.ROOT).contains(query)
                    || user.getId().toLowerCase(Locale.ROOT).contains(query)
                    || user.getEmail().toLowerCase(Locale.ROOT).contains(query);
            boolean matchesCategory = category == null || "All categories".equals(category)
                    || category.equals(type);
            return matchesSearch && matchesCategory && ("All".equals(selectedType) || selectedType.equals(type));
        });
        int students = (int) borrowers().stream().filter(user -> user instanceof Student).count();
        int faculty = (int) borrowers().stream().filter(user -> user instanceof Faculty).count();
        borrowerSummary.setText(borrowers().size() + " registered borrowers");
        borrowerFooter.setText("Showing " + filteredBorrowers.size() + " of " + borrowers().size()
                + " borrowers · " + students + " students · " + faculty + " faculty");
        allBorrowersTab.setText("All borrowers   " + borrowers().size());
        studentsTab.setText("Students   " + students);
        facultyTab.setText("Faculty members   " + faculty);
    }

    private void updateTabStyle(Label selected) {
        for (Label tab : new Label[]{allBorrowersTab, studentsTab, facultyTab}) {
            tab.getStyleClass().removeAll("tab-selected", "tab-label");
            tab.getStyleClass().add(tab == selected ? "tab-selected" : "tab-label");
        }
    }
}
