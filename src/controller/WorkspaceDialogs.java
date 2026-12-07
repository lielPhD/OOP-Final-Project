package controller;

import equipments.Camera;
import equipments.Equipment;
import equipments.HDMI;
import equipments.Keyboard;
import equipments.Laptop;
import equipments.Projector;
import equipments.Speaker;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import reports.Report;
import users.Borrower;
import users.User;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

final class WorkspaceDialogs {
    private static final ButtonType SAVE = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);

    private WorkspaceDialogs() {
    }

    static String promptFacultyVerification(AppController app, Node owner) {
        while (true) {
            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setTitle("Faculty verification");
            setOwner(dialog, owner);
            ThemeManager.styleDialog(dialog.getDialogPane());
            ButtonType verify = new ButtonType("Verify", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(verify, ButtonType.CANCEL);

            Label message = new Label(
                    "Only the administrator and faculty members can add/remove equipment.\n"
                    + "If you are a faculty member, enter your Faculty ID:");
            message.setWrapText(true);
            message.setMaxWidth(420);
            TextField facultyIdField = new TextField();
            facultyIdField.setPromptText("Enter your Faculty ID");

            GridPane form = form();
            form.add(message, 0, 0, 2, 1);
            addRow(form, 1, "Faculty ID", facultyIdField);
            dialog.getDialogPane().setContent(form);

            if (dialog.showAndWait().orElse(ButtonType.CANCEL) != verify) {
                return null;
            }
            String enteredId = facultyIdField.getText() == null ? "" : facultyIdField.getText().trim();
            if (app.verifyFacultyId(enteredId)) {
                return enteredId;
            }
            error(owner, "Invalid Faculty ID. Only administrators and faculty members with a matching Faculty ID can add or remove equipment.");
        }
    }

    static boolean addEquipment(AppController app, Node owner) {
        String facultyId = null;
        if (!app.isAdmin()) {
            facultyId = promptFacultyVerification(app, owner);
            if (facultyId == null) {
                return false;
            }
        }
        Dialog<ButtonType> dialog = dialog(owner, "Add equipment");
        TextField id = new TextField();
        TextField name = new TextField();
        TextField brand = new TextField();
        TextField quantity = new TextField("1");
        ComboBox<String> category = new ComboBox<>();
        category.getItems().addAll("Laptop", "Camera", "Projector", "Audio equipment", "Keyboard", "Cable");
        category.setValue("Laptop");
        GridPane form = form();
        addRow(form, 0, "Equipment ID", id);
        addRow(form, 1, "Name", name);
        addRow(form, 2, "Category", category);
        addRow(form, 3, "Brand", brand);
        addRow(form, 4, "Quantity", quantity);
        dialog.getDialogPane().setContent(form);
        if (dialog.showAndWait().orElse(ButtonType.CANCEL) != SAVE) {
            return false;
        }
        try {
            int total = Integer.parseInt(quantity.getText().trim());
            if (total < 1) {
                throw new IllegalArgumentException("Quantity must be at least one.");
            }
            Equipment equipment = createEquipment(id.getText().trim(), name.getText().trim(),
                    brand.getText().trim(), total, category.getValue());
            if (app.isAdmin()) {
                app.addEquipment(equipment);
            } else {
                app.addEquipment(equipment, facultyId);
            }
            information(owner, "Add equipment", "Equipment successfully added.");
            return true;
        } catch (IllegalArgumentException | IllegalStateException exception) {
            error(owner, exception.getMessage());
            return false;
        } catch (IOException exception) {
            error(owner, "Equipment was added but could not be saved: " + exception.getMessage());
            return false;
        }
    }

    static void addBorrower(AppController app, Node owner) {
        Dialog<ButtonType> dialog = dialog(owner, "Add borrower");
        TextField name = new TextField();
        TextField email = new TextField();
        ComboBox<String> type = new ComboBox<>();
        type.getItems().addAll("Student", "Faculty");
        type.setValue("Student");
        TextField schoolId = new TextField();
        TextField programOrDepartment = new TextField();
        TextField yearOrCollege = new TextField();
        PasswordField password = new PasswordField();
        password.setPromptText("Set a temporary password");
        GridPane form = form();
        addRow(form, 0, "Full name", name);
        addRow(form, 1, "School email", email);
        addRow(form, 2, "Borrower type", type);
        addRow(form, 3, "Student / faculty ID", schoolId);
        addRow(form, 4, "Program / department", programOrDepartment);
        addRow(form, 5, "Year level / college", yearOrCollege);
        addRow(form, 6, "Temporary password", password);
        dialog.getDialogPane().setContent(form);
        if (dialog.showAndWait().orElse(ButtonType.CANCEL) != SAVE) {
            return;
        }
        try {
            if ("Student".equals(type.getValue())) {
                int year = Integer.parseInt(yearOrCollege.getText().trim());
                app.registerStudent(name.getText(), email.getText(), password.getText(),
                        schoolId.getText(), programOrDepartment.getText(), year);
            } else {
                app.registerFaculty(name.getText(), email.getText(), password.getText(),
                        schoolId.getText(), programOrDepartment.getText(), yearOrCollege.getText());
            }
        } catch (IllegalArgumentException exception) {
            error(owner, "Could not add borrower: " + exception.getMessage());
        } catch (IOException exception) {
            error(owner, "Borrower was created but could not be saved: " + exception.getMessage());
        }
    }

    static boolean newBorrowing(AppController app, Node owner) {
        if (app.isAdmin()) {
            error(owner, "Administrators cannot borrow equipment.");
            return false;
        }
        Dialog<ButtonType> dialog = dialog(owner, "New borrowing");
        List<User> borrowers = app.getUsers().stream()
                .filter(user -> user instanceof Borrower)
                .collect(Collectors.toList());
        ComboBox<User> borrower = new ComboBox<>();
        borrower.getItems().setAll(borrowers);
        borrower.setConverter(WorkspaceUi.converter(User::getUsername));
        borrower.setValue(app.getCurrentUser());
        borrower.setDisable(true);
        ComboBox<Equipment> equipment = new ComboBox<>();
        equipment.getItems().setAll(app.getEquipments().stream()
                .filter(item -> item.getAvailableCount() > 0)
                .collect(Collectors.toList()));
        equipment.setConverter(WorkspaceUi.converter(item -> item.getName() + " (" + item.getId() + ")"));
        if (!equipment.getItems().isEmpty()) {
            equipment.setValue(equipment.getItems().get(0));
        }
        TextField purpose = new TextField();
        GridPane form = form();
        addRow(form, 0, "Borrower", borrower);
        addRow(form, 1, "Equipment", equipment);
        addRow(form, 2, "Purpose", purpose);
        dialog.getDialogPane().setContent(form);
        if (dialog.showAndWait().orElse(ButtonType.CANCEL) != SAVE) {
            return false;
        }
        try {
            if (borrower.getValue() == null || equipment.getValue() == null) {
                throw new IllegalArgumentException("Select a borrower and available equipment.");
            }
            Report report = app.borrow(equipment.getValue().getId(), purpose.getText());
            information(owner, "Borrowing successful",
                    "Borrowing successful.\nDue date: " + WorkspaceUi.date(report.getDueDate()));
            return true;
        } catch (IllegalArgumentException | IllegalStateException exception) {
            error(owner, exception.getMessage());
            return false;
        } catch (IOException exception) {
            error(owner, "Borrowing was recorded but could not be saved: " + exception.getMessage());
            return false;
        }
    }

    static void profile(User user, Node owner) {
        String details = user.getUsername() + "\n" + user.getEmail() + "\n"
                + WorkspaceUi.userDetails(user) + "\n" + WorkspaceUi.userCategory(user);
        information(owner, "Borrower profile", details);
    }

    static void information(Node owner, String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        ThemeManager.styleDialog(alert.getDialogPane());
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        setOwner(alert, owner);
        alert.showAndWait();
    }

    static void error(Node owner, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        ThemeManager.styleDialog(alert.getDialogPane());
        alert.setTitle("Unable to complete action");
        alert.setHeaderText(null);
        alert.setContentText(message == null ? "The action could not be completed." : message);
        setOwner(alert, owner);
        alert.showAndWait();
    }

    private static Dialog<ButtonType> dialog(Node owner, String title) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(title);
        setOwner(dialog, owner);
        ThemeManager.styleDialog(dialog.getDialogPane());
        dialog.getDialogPane().getButtonTypes().addAll(SAVE, ButtonType.CANCEL);
        return dialog;
    }

    private static GridPane form() {
        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(10);
        form.setPadding(new Insets(14));
        return form;
    }

    private static void addRow(GridPane form, int row, String caption, Node input) {
        Label label = new Label(caption);
        label.setMinWidth(130);
        form.add(label, 0, row);
        input.setStyle("-fx-pref-width: 290px;");
        form.add(input, 1, row);
    }

    private static Equipment createEquipment(String id, String name, String brand, int count, String category) {
        Equipment.Status status = Equipment.Status.AVAILABLE;
        Equipment.Condition condition = Equipment.Condition.WORKING;
        switch (category) {
            case "Laptop":
                return new Laptop(id, name, count, count, brand, status, condition, Laptop.OperatingSystem.WINDOWS);
            case "Camera":
                return new Camera(id, name, count, count, brand, status, condition, Camera.Type.DSLR);
            case "Projector":
                return new Projector(id, name, count, count, brand, status, condition, Projector.Connection.HDMI);
            case "Audio equipment":
                return new Speaker(id, name, count, count, brand, status, condition, Speaker.PowerType.PLUGIN);
            case "Keyboard":
                return new Keyboard(id, name, count, count, brand, status, condition,
                        Keyboard.Connection.WIRED, Keyboard.Type.MEMBRANE);
            case "Cable":
                return new HDMI(id, name, count, count, brand, status, condition, HDMI.Version.V2_0, 2.0);
            default:
                throw new IllegalArgumentException("Select a supported equipment category.");
        }
    }

    private static void setOwner(Dialog<?> dialog, Node owner) {
        if (owner.getScene() != null && owner.getScene().getWindow() != null) {
            dialog.initOwner(owner.getScene().getWindow());
        }
    }
}
