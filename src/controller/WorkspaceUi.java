package controller;

import equipments.Camera;
import equipments.Equipment;
import equipments.ExtensionCord;
import equipments.HDMI;
import equipments.Keyboard;
import equipments.Laptop;
import equipments.LaptopCharger;
import equipments.Mouse;
import equipments.PhoneCharger;
import equipments.Projector;
import equipments.Speaker;
import equipments.VGA;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.util.Callback;
import javafx.util.StringConverter;
import reports.Report;
import users.Faculty;
import users.Student;
import users.User;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.Function;

final class WorkspaceUi {
    static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy");

    private WorkspaceUi() {
    }

    static String category(Equipment equipment) {
        String name = equipment.getName().toLowerCase(Locale.ROOT);
        if (equipment instanceof Laptop) {
            return "Laptops";
        }
        if (name.contains("tablet") || name.contains("ipad")) {
            return "Tablets";
        }
        if (equipment instanceof Camera) {
            return "Cameras";
        }
        if (equipment instanceof Projector) {
            return "Projectors";
        }
        if (equipment instanceof Speaker) {
            return "Audio equipment";
        }
        if (name.contains("ball") || name.contains("volleyball") || name.contains("football")) {
            return "Sports equipment";
        }
        if (equipment instanceof ExtensionCord || equipment instanceof HDMI || equipment instanceof Keyboard
                || equipment instanceof LaptopCharger || equipment instanceof Mouse
                || equipment instanceof PhoneCharger || equipment instanceof VGA) {
            return "Accessories & peripherals";
        }
        return "Other";
    }

    static String loanStatus(Report report) {
        if (report.getBorrowDate() == null) {
            return "Pending";
        }
        LocalDate today = LocalDate.now();
        if (report.getDueDate() != null && report.getDueDate().isBefore(today)) {
            return "Overdue";
        }
        if (report.getDueDate() != null && report.getDueDate().isEqual(today)) {
            return "Due today";
        }
        return "Borrowed";
    }

    static String userCategory(User user) {
        return user instanceof Student ? "Student" : user instanceof Faculty ? "Faculty member" : "Admin";
    }

    static String userDetails(User user) {
        if (user instanceof Student) {
            Student student = (Student) user;
            return student.getStudentNumber() + " · Grade " + student.getYearLevel();
        }
        if (user instanceof Faculty) {
            Faculty faculty = (Faculty) user;
            return faculty.getStaffId() + " · " + faculty.getDepartment();
        }
        return user.getId();
    }

    static String date(LocalDate date) {
        return date == null ? "—" : DATE_FORMAT.format(date);
    }

    static Label statusLabel(String status) {
        Label label = new Label(status);
        label.getStyleClass().add("status-pill");
        switch (status) {
            case "Available":
            case "Student":
                label.getStyleClass().add("status-available");
                break;
            case "Faculty member":
                label.getStyleClass().add("status-faculty");
                break;
            case "Borrowed":
                label.getStyleClass().add("status-borrowed");
                break;
            case "Overdue":
            case "Out of stock":
                label.getStyleClass().add("status-overdue");
                break;
            case "Due today":
                label.getStyleClass().add("status-due");
                break;
            default:
                label.getStyleClass().add("status-pending");
                break;
        }
        return label;
    }

    static <S> void stringColumn(TableColumn<S, String> column, Function<S, String> value) {
        column.setCellValueFactory(cell -> new SimpleStringProperty(value.apply(cell.getValue())));
    }

    static <S> void statusColumn(TableColumn<S, String> column) {
        column.setCellFactory(ignored -> new TableCell<S, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty || item == null ? null : statusLabel(item));
                setText(null);
            }
        });
    }

    static <T> StringConverter<T> converter(Function<T, String> display) {
        return new StringConverter<T>() {
            @Override
            public String toString(T value) {
                return value == null ? "" : display.apply(value);
            }

            @Override
            public T fromString(String value) {
                return null;
            }
        };
    }

    static <S, T> Callback<TableColumn<S, T>, TableCell<S, T>> buttonCell(
            String text, Function<S, String> buttonLabel, java.util.function.Consumer<S> action) {
        return column -> new TableCell<S, T>() {
            private final javafx.scene.control.Button button = new javafx.scene.control.Button();

            {
                button.getStyleClass().add("action-button");
                button.setOnAction(event -> {
                    S item = getTableView().getItems().get(getIndex());
                    action.accept(item);
                });
            }

            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getIndex() < 0 || getIndex() >= getTableView().getItems().size()) {
                    setGraphic(null);
                    return;
                }
                S row = getTableView().getItems().get(getIndex());
                button.setText(buttonLabel == null ? text : buttonLabel.apply(row));
                setGraphic(button);
            }
        };
    }
}
