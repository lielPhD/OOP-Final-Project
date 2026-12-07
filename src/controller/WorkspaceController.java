package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.shape.SVGPath;
import javafx.scene.layout.StackPane;
import users.Admin;

import java.io.IOException;
import java.util.function.Supplier;

public class WorkspaceController {
    private static final String SUN_ICON_PATH =
            "M12 8a4 4 0 1 0 0 8 4 4 0 1 0 0-8Z M12 2v2 M12 20v2 M4.93 4.93l1.41 1.41 "
            + "M17.66 17.66l1.41 1.41 M2 12h2 M20 12h2 M6.34 17.66l-1.41 1.41 M19.07 4.93l-1.41 1.41";
    private static final String MOON_ICON_PATH =
            "M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z";

    private final AppController appController;
    private final Runnable logoutAction;

    @FXML
    private StackPane pageHost;
    @FXML
    private Label accountName;
    @FXML
    private Label accountCaption;
    @FXML
    private Label schoolTagline;
    @FXML
    private Button overviewButton;
    @FXML
    private Button equipmentButton;
    @FXML
    private Button borrowingButton;
    @FXML
    private Button borrowersButton;
    @FXML
    private Button historyButton;
    @FXML
    private Button themeToggleButton;
    @FXML
    private javafx.scene.control.MenuButton accountMenu;
    @FXML
    private Label brandIcon;

    public WorkspaceController() throws IOException {
        this(new AppController(), () -> { });
    }

    public WorkspaceController(AppController appController) {
        this(appController, () -> { });
    }

    public WorkspaceController(AppController appController, Runnable logoutAction) {
        this.appController = appController;
        this.logoutAction = logoutAction;
    }

    @FXML
    private void initialize() {
        boolean isAdmin = appController.isAdmin();
        if (appController.getCurrentUser() != null) {
            accountName.setText(isAdmin
                    ? "School admin" : appController.getCurrentUser().getUsername());
        }
        accountCaption.setText(isAdmin ? "Administrator workspace" : "Borrower workspace");
        schoolTagline.setText(isAdmin ? "Equipment administrator" : "Equipment borrowing");
        historyButton.setVisible(isAdmin);
        historyButton.setManaged(isAdmin);
        installIcons();
        showDashboard();
    }

    private void installIcons() {
        overviewButton.setGraphic(icon("M3 3h7v7H3z M14 3h7v7h-7z M3 14h7v7H3z M14 14h7v7h-7z"));
        equipmentButton.setGraphic(icon("M12 2 21 6.5 12 11 3 6.5 12 2Z M3 6.5V17L12 22V11 M21 6.5V17L12 22"));
        borrowingButton.setGraphic(icon("M4 7h15l-3-3 M20 7l-4 3 M20 17H5l3 3 M4 17l4-3"));
        borrowersButton.setGraphic(icon("M16 20v-1.6a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4V20 M9 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8 M22 20v-1.6a4 4 0 0 0-3-3.87 M16 3.13a4 4 0 0 1 0 7.75"));
        historyButton.setGraphic(icon("M12 3a9 9 0 1 0 9 9 M12 7v5l3 2 M16 3h5v5"));
        brandIcon.setGraphic(icon("M12 2 21 6.5 12 11 3 6.5 12 2Z M3 6.5V17L12 22V11 M21 6.5V17L12 22"));
        brandIcon.setText("");
        for (Button button : new Button[]{overviewButton, equipmentButton, borrowingButton,
                borrowersButton, historyButton}) {
            button.setGraphicTextGap(12);
        }
        updateThemeIcon();
    }

    private void updateThemeIcon() {
        boolean darkMode = ThemeManager.isDarkMode();
        SVGPath themeIcon = new SVGPath();
        themeIcon.setContent(darkMode ? MOON_ICON_PATH : SUN_ICON_PATH);
        themeIcon.getStyleClass().add("theme-icon");
        themeToggleButton.setGraphic(themeIcon);
        themeToggleButton.setText("");
        themeToggleButton.setTooltip(new Tooltip(darkMode ? "Switch to light mode" : "Switch to dark mode"));
        themeToggleButton.setAccessibleText(darkMode ? "Switch to light mode" : "Switch to dark mode");
    }

    private SVGPath icon(String path) {
        SVGPath icon = new SVGPath();
        icon.setContent(path);
        icon.getStyleClass().add("nav-icon");
        return icon;
    }

    @FXML
    private void showDashboard() {
        navigate("/view/Dashboard.fxml", () -> new DashboardController(appController, this::showBorrowing),
                overviewButton);
    }

    @FXML
    private void showEquipment() {
        navigate("/view/Equipment.fxml", () -> new EquipmentController(appController), equipmentButton);
    }

    @FXML
    private void showBorrowing() {
        navigate("/view/Borrowing.fxml", () -> new BorrowingController(appController, false), borrowingButton);
    }

    @FXML
    private void showBorrowers() {
        navigate("/view/Borrowers.fxml", () -> new BorrowersController(appController), borrowersButton);
    }

    @FXML
    private void showHistory() {
        if (!appController.isAdmin()) {
            return;
        }
        navigate("/view/Borrowing.fxml", () -> new BorrowingController(appController, true), historyButton);
    }

    @FXML
    private void toggleTheme() {
        if (themeToggleButton.getScene() != null) {
            ThemeManager.setDarkMode(themeToggleButton.getScene(), !ThemeManager.isDarkMode());
        }
        updateThemeIcon();
    }

    @FXML
    private void logout() {
        try {
            appController.logout();
            logoutAction.run();
        } catch (IOException exception) {
            WorkspaceDialogs.error(accountMenu, "Could not save application data before logging out: "
                    + exception.getMessage());
        }
    }

    private void navigate(String resource, Supplier<Object> controller, Button activeButton) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(resource));
            loader.setControllerFactory(type -> controller.get());
            Parent page = loader.load();
            pageHost.getChildren().setAll(page);
            for (Button button : new Button[]{overviewButton, equipmentButton, borrowingButton,
                    borrowersButton, historyButton}) {
                button.getStyleClass().remove("nav-button-active");
            }
            activeButton.getStyleClass().add("nav-button-active");
        } catch (IOException exception) {
            throw new IllegalStateException("Could not load workspace page " + resource, exception);
        }
    }

}
