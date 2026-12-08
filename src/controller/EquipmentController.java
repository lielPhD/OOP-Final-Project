package controller;

import equipments.Equipment;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.TreeSet;

public class EquipmentController {
    private final AppController appController;
    private ObservableList<Equipment> equipmentItems;
    private FilteredList<Equipment> filteredEquipment;
    private String tabStatus = "All";

    @FXML private TextField searchField;
    @FXML private ComboBox<String> categoryFilter;
    @FXML private ComboBox<String> statusFilter;
    @FXML private TableView<Equipment> equipmentTable;
    @FXML private TableColumn<Equipment, String> equipmentName;
    @FXML private TableColumn<Equipment, String> equipmentCategory;
    @FXML private TableColumn<Equipment, String> equipmentTotal;
    @FXML private TableColumn<Equipment, String> equipmentAvailable;
    @FXML private TableColumn<Equipment, String> equipmentOnLoan;
    @FXML private TableColumn<Equipment, String> equipmentStatus;
    @FXML private TableColumn<Equipment, String> equipmentAction;
    @FXML private Label allEquipmentTab;
    @FXML private Label availableTab;
    @FXML private Label outOfStockTab;
    @FXML private Label equipmentSummary;
    @FXML private Label equipmentFooter;

    public EquipmentController() throws IOException {
        this(new AppController());
    }

    public EquipmentController(AppController appController) {
        this.appController = appController;
    }

    @FXML
    private void initialize() {
        equipmentTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        WorkspaceUi.stringColumn(equipmentName, item -> item.getName() + "\n" + item.getId()
                + " · " + item.getBrand());
        WorkspaceUi.stringColumn(equipmentCategory, WorkspaceUi::category);
        WorkspaceUi.stringColumn(equipmentTotal, item -> String.valueOf(item.getTotalCount()));
        WorkspaceUi.stringColumn(equipmentAvailable, item -> String.valueOf(item.getAvailableCount()));
        WorkspaceUi.stringColumn(equipmentOnLoan,
                item -> String.valueOf(item.getTotalCount() - item.getAvailableCount()));
        WorkspaceUi.stringColumn(equipmentStatus,
                item -> item.getAvailableCount() == 0 ? "Out of stock" : "Available");
        WorkspaceUi.statusColumn(equipmentStatus);
        equipmentAction.setCellFactory(WorkspaceUi.buttonCell("Remove", null, this::removeEquipment));

        TreeSet<String> categories = new TreeSet<>();
        appController.getEquipments().forEach(item -> categories.add(WorkspaceUi.category(item)));
        categoryFilter.getItems().add("All categories");
        categoryFilter.getItems().addAll(categories);
        categoryFilter.setValue("All categories");
        statusFilter.getItems().addAll("All statuses", "Available", "Out of stock");
        statusFilter.setValue("All statuses");
        equipmentItems = FXCollections.observableArrayList(appController.getEquipments());
        filteredEquipment = new FilteredList<>(equipmentItems);
        equipmentTable.setItems(filteredEquipment);
        equipmentTable.setPlaceholder(new Label("No equipment matches these filters."));
        equipmentAction.setVisible(true);

        searchField.textProperty().addListener((observable, oldValue, newValue) -> refreshFilter());
        categoryFilter.valueProperty().addListener((observable, oldValue, newValue) -> refreshFilter());
        statusFilter.valueProperty().addListener((observable, oldValue, newValue) -> refreshFilter());
        refreshFilter();
    }

    @FXML private void showAll() { tabStatus = "All"; updateTabStyle(allEquipmentTab); refreshFilter(); }
    @FXML private void showAvailable() { tabStatus = "Available"; updateTabStyle(availableTab); refreshFilter(); }
    @FXML private void showOutOfStock() { tabStatus = "Out of stock"; updateTabStyle(outOfStockTab); refreshFilter(); }

    @FXML
    private void addEquipment() {
        if (WorkspaceDialogs.addEquipment(appController, equipmentTable)) {
            refreshData();
        }
    }

    private void removeEquipment(Equipment equipment) {
        String facultyId = null;
        if (!appController.isAdmin()) {
            facultyId = WorkspaceDialogs.promptFacultyVerification(appController, equipmentTable);
            if (facultyId == null) {
                return;
            }
        }
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Remove " + equipment.getName() + " from the inventory?", ButtonType.OK, ButtonType.CANCEL);
        ThemeManager.styleDialog(confirmation.getDialogPane());
        confirmation.setHeaderText("Remove equipment");
        confirmation.initOwner(equipmentTable.getScene().getWindow());
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }
        try {
            if (appController.isAdmin()) {
                appController.removeEquipment(equipment.getId());
            } else {
                appController.removeEquipment(equipment.getId(), facultyId);
            }
            refreshData();
            WorkspaceDialogs.information(equipmentTable, "Remove equipment", "Equipment successfully removed.");
        } catch (IllegalArgumentException | IllegalStateException exception) {
            WorkspaceDialogs.error(equipmentTable, exception.getMessage());
        } catch (IOException exception) {
            WorkspaceDialogs.error(equipmentTable, "Equipment was removed but could not be saved: "
                    + exception.getMessage());
        }
    }

    private void refreshData() {
        equipmentItems.setAll(appController.getEquipments());
        TreeSet<String> categories = new TreeSet<>();
        appController.getEquipments().forEach(item -> categories.add(WorkspaceUi.category(item)));
        categoryFilter.getItems().setAll("All categories");
        categoryFilter.getItems().addAll(categories);
        equipmentSummary.setText(appController.getEquipments().stream()
                .mapToInt(Equipment::getTotalCount).sum() + " total items · "
                + appController.getEquipments().stream().mapToInt(Equipment::getAvailableCount).sum()
                + " available");
        refreshFilter();
    }

    private void refreshFilter() {
        if (filteredEquipment == null) {
            return;
        }
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase(Locale.ROOT);
        String category = categoryFilter.getValue();
        String status = statusFilter.getValue();
        filteredEquipment.setPredicate(item -> {
            String itemStatus = item.getAvailableCount() == 0 ? "Out of stock" : "Available";
            boolean matchesQuery = query.isEmpty() || item.getName().toLowerCase(Locale.ROOT).contains(query)
                    || item.getId().toLowerCase(Locale.ROOT).contains(query)
                    || item.getBrand().toLowerCase(Locale.ROOT).contains(query);
            boolean matchesCategory = category == null || "All categories".equals(category)
                    || category.equals(WorkspaceUi.category(item));
            boolean matchesStatus = status == null || "All statuses".equals(status) || status.equals(itemStatus);
            return matchesQuery && matchesCategory && matchesStatus
                    && ("All".equals(tabStatus) || tabStatus.equals(itemStatus));
        });
        equipmentFooter.setText("Showing " + filteredEquipment.size() + " equipment types");
        equipmentSummary.setText(appController.getEquipments().stream().mapToInt(Equipment::getTotalCount).sum()
                + " total items · " + appController.getEquipments().stream()
                .mapToInt(Equipment::getAvailableCount).sum() + " available");
    }

    private void updateTabStyle(Label selected) {
        List<Label> tabs = new ArrayList<>();
        tabs.add(allEquipmentTab);
        tabs.add(availableTab);
        tabs.add(outOfStockTab);
        for (Label tab : tabs) {
            tab.getStyleClass().removeAll("tab-selected", "tab-label");
            tab.getStyleClass().add(tab == selected ? "tab-selected" : "tab-label");
        }
    }
}
