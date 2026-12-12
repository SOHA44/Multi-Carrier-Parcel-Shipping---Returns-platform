package GUI;

import Pickup.CancelPickupCommand;
import Pickup.Pickup;
import Pickup.PickupAuditDAO;
import Pickup.PickupManager;
import Pickup.PickupValidationException;
import Pickup.ReschedulePickupCommand;
import Pickup.SchedulePickupCommand;
import Pickup.ConfirmPickupCommand;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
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
import java.util.function.Function;

public class PickupScreen {

    private final PickupManager manager = new PickupManager();
    private final ObservableList<Pickup> pickups = FXCollections.observableArrayList();
    private final ObservableList<PickupAuditDAO.AuditEntry> auditRows = FXCollections.observableArrayList();

    private final TableView<Pickup> table = new TableView<>(pickups);
    private final TextField shipmentField = new TextField();
    private final TextField addressField = new TextField();
    private final DatePicker dateField = new DatePicker();
    private final TextField timeField = new TextField();
    private final Label messageLabel = new Label();

    public void show(Stage stage) {
        show(stage, 0);
    }

    // tabIndex: 0 = Pickups, 1 = Audit History
    public void show(Stage stage, int tabIndex) {

        Label title = new Label("Pickups");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        TabPane tabs = new TabPane(
                new Tab("Pickups", buildPickupsTab()),
                new Tab("Audit History", buildAuditTab()));
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.getSelectionModel().select(tabIndex);
        VBox.setVgrow(tabs, Priority.ALWAYS);

        Button back = new Button("Back");
        back.setOnAction(e -> new DispatchDashboard().show(stage));

        VBox root = new VBox(12, title, tabs, back);
        root.setPadding(new Insets(16));

        refresh();
        stage.setTitle("Pickups");
        stage.setScene(new Scene(root, 960, 680));
        stage.show();
    }

    // ############### pickups tab  ################################

    private VBox buildPickupsTab() {
        shipmentField.setPromptText("Shipment ID");
        addressField.setPromptText("Pickup address");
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
        form.addRow(r++, new Label("Shipment ID"), shipmentField);
        form.addRow(r++, new Label("Address"), addressField);
        form.addRow(r++, new Label("Date"), dateField);
        form.addRow(r++, new Label("Time"), timeField);

        Button scheduleBtn = new Button("Schedule new pickup");
        scheduleBtn.setOnAction(e -> schedule());
        Button confirmBtn = new Button("Confirm selected");
        confirmBtn.setOnAction(e -> confirm());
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

        VBox box = new VBox(12, form, new HBox(10, scheduleBtn, confirmBtn, rescheduleBtn, cancelBtn, refreshBtn),
                messageLabel, table);
        box.setPadding(new Insets(12));
        return box;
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
            int shipmentId = Integer.parseInt(shipmentField.getText().trim());
            Pickup pickup = new Pickup(0, shipmentId, addressField.getText(), readTime());

            manager.executeCommand(new SchedulePickupCommand(manager, pickup));

            showOk("Pickup #" + pickup.getId() + " scheduled");
            shipmentField.clear();
            addressField.clear();
            timeField.clear();
            dateField.setValue(null);
            refresh();
        } catch (NumberFormatException ex) {
            showError("Shipment ID must be a number");
        } catch (PickupValidationException ex) {
            showError(ex.getMessage());
        }
    }

    private void reschedule() {
        Pickup selected = selectedPickup();
        if (selected == null) {
            return;
        }
        try {
            manager.executeCommand(new ReschedulePickupCommand(manager, selected.getId(), readTime()));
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
            manager.executeCommand(new CancelPickupCommand(manager, selected.getId()));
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
            manager.executeCommand(new ConfirmPickupCommand(manager, selected.getId()));
            showOk("Pickup #" + selected.getId() + " confirmed");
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

    private void refresh() {
        pickups.setAll(manager.getAllPickups());
        auditRows.setAll(manager.getAuditHistory());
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