package GUI;

import Pickup.AssignPickupCommand;
import Pickup.CancelPickupCommand;
import Pickup.CompletePickupCommand;
import Pickup.ConfirmPickupCommand;
import Pickup.Dispatch;
import Pickup.DispatchDAO;
import Pickup.Pickup;
import Pickup.PickupAuditDAO;
import Pickup.PickupDAO;
import Pickup.PickupService;
import Pickup.PickupManager;
import Pickup.PickupValidationException;
import Pickup.ReschedulePickupCommand;
import Pickup.SchedulePickupCommand;

import Users.Session;
import Users.UserRole;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public class PickupScreen {

    private final PickupService manager = new PickupService();
    private final PickupManager invoker = new PickupManager();
    private final ObservableList<Pickup> pickups = FXCollections.observableArrayList();
    private final FilteredList<Pickup> pickupRows = new FilteredList<>(pickups, p -> true);
    private final FilteredList<Pickup> dispatchRows = new FilteredList<>(pickups, p -> true);
    private final ObservableList<PickupAuditDAO.AuditEntry> auditRows = FXCollections.observableArrayList();

    private final TableView<Pickup> table = new TableView<>(pickupRows);
    private final TableView<Pickup> dispatchTable = new TableView<>(dispatchRows);
    private final ComboBox<String> filterBox = new ComboBox<>();

    private final ComboBox<PickupDAO.ShipmentOption> shipmentBox = new ComboBox<>();
    private Integer preselectShipmentId;
    private final TextField addressField = new TextField();
    private final DatePicker dateField = new DatePicker();
    private final TextField timeField = new TextField();
    private final Label messageLabel = new Label();

    private Map<Integer, Dispatch> assignments = new HashMap<>();
    private final ComboBox<DispatchDAO.StaffMember> staffBox = new ComboBox<>();
    private final Label dispatchMessage = new Label();

    public void show(Stage stage) {
        show(stage, 0);
    }


    public void show(Stage stage, int tabIndex, int shipmentId) {
        this.preselectShipmentId = shipmentId;
        show(stage, tabIndex);
    }

    // tabIndex: 0 = Pickups, 1 = Dispatch, 2 = Audit History
    public void show(Stage stage, int tabIndex) {

        Label title = new Label("Pickups");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        TabPane tabs = new TabPane(
                new Tab("Pickups", buildPickupsTab()),
                new Tab("Dispatch", buildDispatchTab()),
                new Tab("Audit History", buildAuditTab()));
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.getSelectionModel().select(tabIndex);
        VBox.setVgrow(tabs, Priority.ALWAYS);

        Button back = new Button("Back");
        back.setOnAction(e -> {
            if (Session.get().getRole() == UserRole.ADMIN) {
                new AdminDashboard().show(stage);
            } else {
                new DispatchDashboard().show(stage);
            }
        });

        VBox root = new VBox(12, title, tabs, back);
        root.setPadding(new Insets(16));

        refresh();
        stage.setTitle("Pickups");
        stage.setScene(new Scene(root, 960, 680));
        stage.show();
    }

    // ############### pickups tab  ################################

    private VBox buildPickupsTab() {
        shipmentBox.setPromptText("Choose shipment  (ID | tracking | sender -> receiver)");
        shipmentBox.setMaxWidth(Double.MAX_VALUE);
        addressField.setPromptText("Filled automatically from the shipment");
        addressField.setEditable(false);
        shipmentBox.valueProperty().addListener((o, a, picked) ->
                addressField.setText(picked == null || picked.address() == null ? "" : picked.address()));
        timeField.setPromptText("HH:mm  (e.g. 14:30)");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        ColumnConstraints labels = new ColumnConstraints();
        ColumnConstraints fields = new ColumnConstraints();
        fields.setHgrow(Priority.ALWAYS);
        form.getColumnConstraints().addAll(labels, fields);
        dateField.setMaxWidth(Double.MAX_VALUE);

        int r = 0;
        form.addRow(r++, new Label("Shipment"), shipmentBox);
        form.addRow(r++, new Label("Address"), addressField);
        form.addRow(r++, new Label("Date"), dateField);
        form.addRow(r++, new Label("Time"), timeField);

        Button scheduleBtn = new Button("Schedule new pickup");
        scheduleBtn.setOnAction(e -> schedule());
        Button confirmBtn = new Button("Confirm selected");
        confirmBtn.setOnAction(e -> confirm());
        Button completeBtn = new Button("Mark as picked up");
        completeBtn.setOnAction(e -> complete());
        Button rescheduleBtn = new Button("Reschedule selected");
        rescheduleBtn.setOnAction(e -> reschedule());
        Button cancelBtn = new Button("Cancel selected");
        cancelBtn.setOnAction(e -> cancel());
        Button refreshBtn = new Button("Refresh");
        refreshBtn.setOnAction(e -> refresh());

        messageLabel.setWrapText(true);

        table.setPlaceholder(new Label("No pickups yet"));
        table.getColumns().add(col("ID", p -> String.valueOf(p.getId()), 50));
        table.getColumns().add(col("Shipment", p -> String.valueOf(p.getShipmentId()), 90));
        table.getColumns().add(col("Address", Pickup::getPickupAddress, 280));
        table.getColumns().add(col("Pickup time", p -> formatTime(p.getPickupTime().toString()), 170));
        table.getColumns().add(col("Status", Pickup::getStatus, 110));

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, p) -> {
            if (p != null) {
                dateField.setValue(p.getPickupTime().toLocalDate());
                timeField.setText(p.getPickupTime().toLocalTime().withSecond(0).withNano(0).toString());
            }
        });

        VBox.setVgrow(table, Priority.ALWAYS);

        filterBox.getItems().addAll("All", "Pending", "Confirmed", "Completed", "Cancelled");
        filterBox.setValue("All");
        filterBox.valueProperty().addListener((o, a, b) -> applyFilter());
        HBox filterRow = new HBox(10, new Label("Show"), filterBox);

        VBox box = new VBox(12, form,
                new HBox(10, scheduleBtn, confirmBtn, completeBtn, rescheduleBtn, cancelBtn, refreshBtn),
                messageLabel, filterRow, table);
        box.setPadding(new Insets(12));
        return box;
    }

    // ################# dispatch tab #############################

    private VBox buildDispatchTab() {
        boolean isAdmin = Session.get().getRole() == UserRole.ADMIN;

        staffBox.setPromptText("Choose dispatcher");
        staffBox.setPrefWidth(260);
        Button refreshBtn = new Button("Refresh");
        refreshBtn.setOnAction(e -> refresh());
        dispatchMessage.setWrapText(true);

        HBox controls = new HBox(10);
        if (isAdmin) {
            Button assignBtn = new Button("Assign selected pickup");
            assignBtn.setOnAction(e -> assign());
            controls.getChildren().addAll(new Label("Dispatcher"), staffBox, assignBtn);
        } else {
            CheckBox mineOnly = new CheckBox("Only my pickups");
            mineOnly.selectedProperty().addListener((o, a, on) -> dispatchRows.setPredicate(p -> {
                if (!on) {
                    return true;
                }
                Dispatch d = assignments.get(p.getId());
                return d != null && d.getStaffId() == Session.get().getId();
            }));
            controls.getChildren().addAll(mineOnly, new Label("(only an admin can assign pickups)"));
        }
        controls.getChildren().add(refreshBtn);

        dispatchTable.setPlaceholder(new Label("No pickups to dispatch"));
        dispatchTable.getColumns().add(col("ID", p -> String.valueOf(p.getId()), 50));
        dispatchTable.getColumns().add(col("Address", Pickup::getPickupAddress, 240));
        dispatchTable.getColumns().add(col("Pickup time", p -> formatTime(p.getPickupTime().toString()), 160));
        dispatchTable.getColumns().add(col("Status", Pickup::getStatus, 100));
        dispatchTable.getColumns().add(col("Assigned to", p -> assignments.containsKey(p.getId())
                ? assignments.get(p.getId()).getStaffName() : "-", 160));
        VBox.setVgrow(dispatchTable, Priority.ALWAYS);

        VBox box = new VBox(12, controls, dispatchMessage, dispatchTable);
        box.setPadding(new Insets(12));
        return box;
    }

    private void assign() {
        dispatchMessage.setText("");
        Pickup selected = dispatchTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showDispatchError("Select a pickup from the table first");
            return;
        }
        DispatchDAO.StaffMember staff = staffBox.getValue();
        if (staff == null) {
            showDispatchError("Choose a staff member first");
            return;
        }
        try {
            invoker.executeCommand(new AssignPickupCommand(manager, selected.getId(), staff));
            showDispatchOk("Pickup #" + selected.getId() + " assigned to " + staff.name());
            refresh();
        } catch (PickupValidationException ex) {
            showDispatchError(ex.getMessage());
        }
    }

    private void showDispatchError(String text) {
        dispatchMessage.setStyle("-fx-text-fill: #c62828;");
        dispatchMessage.setText(text);
    }

    private void showDispatchOk(String text) {
        dispatchMessage.setStyle("-fx-text-fill: #2e7d32;");
        dispatchMessage.setText(text);
    }

    // ################## audit tab ######################

    private VBox buildAuditTab() {
        TableView<PickupAuditDAO.AuditEntry> auditTable = new TableView<>(auditRows);
        auditTable.setPlaceholder(new Label("No actions recorded yet"));
        auditTable.getColumns().add(auditCol("#", a -> String.valueOf(a.id()), 50));
        auditTable.getColumns().add(auditCol("Pickup", a -> String.valueOf(a.pickupId()), 70));
        auditTable.getColumns().add(auditCol("Action", PickupAuditDAO.AuditEntry::action, 130));
        auditTable.getColumns().add(auditCol("Time", a -> formatTime(a.time()), 180));
        auditTable.getColumns().add(auditCol("Performed by", PickupAuditDAO.AuditEntry::performedBy, 220));
        VBox.setVgrow(auditTable, Priority.ALWAYS);

        Button refreshBtn = new Button("Refresh");
        refreshBtn.setOnAction(e -> refresh());

        VBox box = new VBox(12, refreshBtn, auditTable);
        box.setPadding(new Insets(12));
        return box;
    }

    // ##################### actions ##########################

    private void schedule() {
        messageLabel.setText("");
        try {
            PickupDAO.ShipmentOption picked = shipmentBox.getValue();
            if (picked == null) {
                showError("Choose a shipment first");
                return;
            }
            int shipmentId = picked.id();
            Pickup pickup = new Pickup(0, shipmentId, picked.address(), readTime());

            invoker.executeCommand(new SchedulePickupCommand(manager, pickup));

            showOk("Pickup #" + pickup.getId() + " scheduled");
            shipmentBox.setValue(null);
            timeField.clear();
            dateField.setValue(null);
            refresh();
        } catch (PickupValidationException ex) {
            showError(ex.getMessage());
        } catch (RuntimeException ex) {
            showError("Unexpected error: " + ex.getMessage());
        }
    }

    private void reschedule() {
        Pickup selected = selectedPickup();
        if (selected == null) {
            return;
        }
        try {
            invoker.executeCommand(new ReschedulePickupCommand(manager, selected.getId(), readTime()));
            showOk("Pickup #" + selected.getId() + " rescheduled");
            refresh();
        } catch (PickupValidationException ex) {
            showError(ex.getMessage());
        }
    }

    private void cancel() {
        Pickup selected = selectedPickup();
        if (selected == null) {
            return;
        }
        try {
            invoker.executeCommand(new CancelPickupCommand(manager, selected.getId()));
            showOk("Pickup #" + selected.getId() + " cancelled");
            refresh();
        } catch (PickupValidationException ex) {
            showError(ex.getMessage());
        }
    }

    private void confirm() {
        Pickup selected = selectedPickup();
        if (selected == null) {
            return;
        }
        try {
            invoker.executeCommand(new ConfirmPickupCommand(manager, selected.getId()));
            showOk("Pickup #" + selected.getId() + " confirmed");
            refresh();
        } catch (PickupValidationException ex) {
            showError(ex.getMessage());
        }
    }

    private void complete() {
        Pickup selected = selectedPickup();
        if (selected == null) {
            return;
        }
        try {
            invoker.executeCommand(new CompletePickupCommand(manager, selected.getId()));
            showOk("Pickup #" + selected.getId() + " marked as picked up");
            refresh();
        } catch (PickupValidationException ex) {
            showError(ex.getMessage());
        }
    }

    // ###################### helpers  ###############################

    private Pickup selectedPickup() {
        Pickup selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Select a pickup from the table first");
        }
        return selected;
    }

    private LocalDateTime readTime() {
        if (dateField.getValue() == null) {
            throw new PickupValidationException("Choose a date");
        }
        try {
            return LocalDateTime.of(dateField.getValue(), LocalTime.parse(timeField.getText().trim()));
        } catch (DateTimeParseException ex) {
            throw new PickupValidationException("Time must look like 14:30");
        }
    }

    private void applyFilter() {
        String f = filterBox.getValue() == null ? "All" : filterBox.getValue();
        pickupRows.setPredicate(p -> switch (f) {
            case "Pending" -> p.getStatus().equals("SCHEDULED");
            case "Confirmed" -> p.getStatus().equals("CONFIRMED");
            case "Completed" -> p.getStatus().equals("COMPLETED");
            case "Cancelled" -> p.getStatus().equals("CANCELLED");
            default -> true;
        });
    }

    private void refresh() {
        assignments = manager.getAssignments();
        pickups.setAll(manager.getAllPickups());

        PickupDAO.ShipmentOption keep = shipmentBox.getValue();
        shipmentBox.getItems().setAll(manager.getShipmentOptions());
        shipmentBox.setValue(null);
        if (preselectShipmentId == null && keep != null) {
            shipmentBox.getItems().stream().filter(o -> o.id() == keep.id()).findFirst()
                    .ifPresent(shipmentBox::setValue);
        }

        if (preselectShipmentId != null) {
            int wanted = preselectShipmentId;
            preselectShipmentId = null;
            var found = shipmentBox.getItems().stream().filter(o -> o.id() == wanted).findFirst();
            if (found.isPresent()) {
                shipmentBox.setValue(found.get());
            } else {
                // not in the list: it already has a pickup (or is not Pending) -> show that pickup
                Pickup existing = null;
                for (Pickup p : pickups) {
                    if (p.getShipmentId() == wanted && !p.getStatus().equals("CANCELLED")) {
                        existing = p;
                    }
                }
                if (existing != null) {
                    table.getSelectionModel().select(existing);
                    showError("Shipment #" + wanted + " already has a pickup (#" + existing.getId() + ", "
                            + existing.getStatus() + "), selected in the table. Use Reschedule / Cancel on it.");
                } else {
                    showError("Shipment #" + wanted + " is not waiting for a pickup (its status is not Pending).");
                }
            }
        }
        auditRows.setAll(manager.getAuditHistory());

        DispatchDAO.StaffMember chosen = staffBox.getValue();
        staffBox.getItems().setAll(manager.getAssignableStaff());
        if (staffBox.getItems().size() == 1) {
            staffBox.setValue(staffBox.getItems().get(0));
        }

        if (chosen != null) {
            staffBox.getItems().stream().filter(s -> s.id() == chosen.id()).findFirst().ifPresent(staffBox::setValue);
        }
    }

    private void showError(String text) {
        messageLabel.setStyle("-fx-text-fill: #c62828;");
        messageLabel.setText(text);
    }

    private void showOk(String text) {
        messageLabel.setStyle("-fx-text-fill: #2e7d32;");
        messageLabel.setText(text);
    }

    // 2026-12-20T10:00:00.123 -> 2026-12-20 10:00:00
    private static String formatTime(String iso) {
        String t = iso.replace('T', ' ');
        return t.length() > 19 ? t.substring(0, 19) : t;
    }

    private TableColumn<Pickup, String> col(String title, Function<Pickup, String> getter, double width) {
        TableColumn<Pickup, String> c = new TableColumn<>(title);
        c.setCellValueFactory(cd -> new SimpleStringProperty(getter.apply(cd.getValue())));
        c.setPrefWidth(width);
        return c;
    }

    private TableColumn<PickupAuditDAO.AuditEntry, String> auditCol(
            String title, Function<PickupAuditDAO.AuditEntry, String> getter, double width) {
        TableColumn<PickupAuditDAO.AuditEntry, String> c = new TableColumn<>(title);
        c.setCellValueFactory(cd -> new SimpleStringProperty(getter.apply(cd.getValue())));
        c.setPrefWidth(width);
        return c;
    }
}