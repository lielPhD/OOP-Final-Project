package controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import users.Faculty;
import users.Student;
import users.User;

import java.io.IOException;

public class LoginController {
    private static final String SUN_ICON_PATH =
            "M12 8a4 4 0 1 0 0 8 4 4 0 1 0 0-8Z M12 2v2 M12 20v2 M4.93 4.93l1.41 1.41 "
            + "M17.66 17.66l1.41 1.41 M2 12h2 M20 12h2 M6.34 17.66l-1.41 1.41 M19.07 4.93l-1.41-1.41";
    private static final String MOON_ICON_PATH =
            "M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z";

    private final AppController appController;
    private final Runnable openWorkspace;

    @FXML
    private Button loginThemeToggleButton;
    @FXML
    private VBox loginForm;
    @FXML
    private VBox signupForm;
    @FXML
    private ScrollPane signupScrollPane;
    @FXML
    private VBox studentDetails;
    @FXML
    private VBox facultyDetails;
    @FXML
    private TextField loginEmail;
    @FXML
    private PasswordField loginPassword;
    @FXML
    private TextField loginVisiblePassword;
    @FXML
    private TextField signupName;
    @FXML
    private TextField signupEmail;
    @FXML
    private PasswordField signupPassword;
    @FXML
    private TextField signupVisiblePassword;
    @FXML
    private PasswordField confirmPassword;
    @FXML
    private TextField confirmVisiblePassword;
    @FXML
    private TextField studentNumber;
    @FXML
    private TextField studentProgram;
    @FXML
    private TextField studentYear;
    @FXML
    private TextField facultyStaffId;
    @FXML
    private TextField facultyDepartment;
    @FXML
    private TextField facultyCollege;
    @FXML
    private ComboBox<String> accountType;
    @FXML
    private Label loginFeedback;
    @FXML
    private Label signupFeedback;

    public LoginController() throws IOException {
        this(new AppController(), () -> { });
    }

    public LoginController(AppController appController, Runnable openWorkspace) {
        this.appController = appController;
        this.openWorkspace = openWorkspace;
    }

    @FXML
    private void initialize() {
        accountType.getItems().addAll("Student", "Faculty");
        accountType.setValue("Student");
        updateAccountFields();
        updateThemeIcon();
    }

    @FXML
    private void toggleTheme() {
        if (loginThemeToggleButton.getScene() != null) {
            ThemeManager.setDarkMode(loginThemeToggleButton.getScene(), !ThemeManager.isDarkMode());
            updateThemeIcon();
        }
    }

    private void updateThemeIcon() {
        boolean darkMode = ThemeManager.isDarkMode();
        SVGPath themeIcon = new SVGPath();
        themeIcon.setContent(darkMode ? MOON_ICON_PATH : SUN_ICON_PATH);
        themeIcon.getStyleClass().add("theme-icon");
        loginThemeToggleButton.setGraphic(themeIcon);
        loginThemeToggleButton.setAccessibleText(darkMode ? "Switch to light mode" : "Switch to dark mode");
        loginThemeToggleButton.setTooltip(
                new Tooltip(darkMode ? "Switch to light mode" : "Switch to dark mode"));
    }

    @FXML
    private void showSignup() {
        loginForm.setVisible(false);
        loginForm.setManaged(false);
        signupScrollPane.setVisible(true);
        signupScrollPane.setManaged(true);
    }

    @FXML
    private void showLogin() {
        signupScrollPane.setVisible(false);
        signupScrollPane.setManaged(false);
        loginForm.setVisible(true);
        loginForm.setManaged(true);
    }

    @FXML
    private void updateAccountFields() {
        boolean student = "Student".equals(accountType.getValue());
        studentDetails.setVisible(student);
        studentDetails.setManaged(student);
        facultyDetails.setVisible(!student);
        facultyDetails.setManaged(!student);
    }

    @FXML
    private void submitLogin() {
        User user = appController.authenticate(loginEmail.getText(), getPassword(loginPassword, loginVisiblePassword));
        if (user == null) {
            showFeedback(loginFeedback, "Email or password is incorrect.", true);
            return;
        }
        showFeedback(loginFeedback, "Signed in as " + user.getUsername() + ".", false);
        openWorkspace.run();
    }

    @FXML
    private void submitSignup() {
        String password = getPassword(signupPassword, signupVisiblePassword);
        if (!password.equals(getPassword(confirmPassword, confirmVisiblePassword))) {
            showFeedback(signupFeedback, "Your passwords do not match.", true);
            return;
        }
        if (password.length() < 8) {
            showFeedback(signupFeedback, "Choose a password with at least 8 characters.", true);
            return;
        }
        try {
            User registered;
            if ("Student".equals(accountType.getValue())) {
                registered = appController.registerStudent(signupName.getText(), signupEmail.getText(), password,
                        studentNumber.getText(), studentProgram.getText(), parseYearLevel(studentYear.getText()));
            } else {
                registered = appController.registerFaculty(signupName.getText(), signupEmail.getText(), password,
                        facultyStaffId.getText(), facultyDepartment.getText(), facultyCollege.getText());
            }
            WorkspaceDialogs.information(signupForm, "Sign up successful",
                    "Account created for " + registered.getUsername() + ". You can now log in.");
            loginEmail.setText(registered.getEmail());
            showLogin();
        } catch (IllegalArgumentException exception) {
            showFeedback(signupFeedback, exception.getMessage(), true);
        } catch (IOException exception) {
            showFeedback(signupFeedback, "Account was created but could not be saved: "
                    + exception.getMessage(), true);
        }
    }

    @FXML
    private void toggleLoginPassword(ActionEvent event) {
        togglePassword(loginPassword, loginVisiblePassword, (Button) event.getSource());
    }

    @FXML
    private void toggleSignupPassword(ActionEvent event) {
        togglePassword(signupPassword, signupVisiblePassword, (Button) event.getSource());
    }

    @FXML
    private void toggleConfirmPassword(ActionEvent event) {
        togglePassword(confirmPassword, confirmVisiblePassword, (Button) event.getSource());
    }

    private int parseYearLevel(String value) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Enter a valid student year level.");
        }
    }

    private void togglePassword(PasswordField password, TextField visiblePassword, Button toggle) {
        boolean show = !visiblePassword.isVisible();
        if (show) {
            visiblePassword.setText(password.getText());
        } else {
            password.setText(visiblePassword.getText());
        }
        password.setVisible(!show);
        password.setManaged(!show);
        visiblePassword.setVisible(show);
        visiblePassword.setManaged(show);
        toggle.setText(show ? "Hide" : "Show");
    }

    private String getPassword(PasswordField password, TextField visiblePassword) {
        return visiblePassword.isVisible() ? visiblePassword.getText() : password.getText();
    }

    private void showFeedback(Label feedback, String message, boolean error) {
        feedback.setText(message);
        feedback.getStyleClass().removeAll("feedback-error", "feedback-success");
        feedback.getStyleClass().add(error ? "feedback-error" : "feedback-success");
    }
}
