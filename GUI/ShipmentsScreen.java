package GUI;

import Pickup.CommandPattern.AssignShipmentCommand;
import Pickup.Dispatch;
import Pickup.DispatchDAO;
import Pickup.Pickup;
import Pickup.CommandPattern.PickupManager;
import Pickup.CommandPattern.PickupService;
import Pickup.PickupValidationException;
import Shipping.shipment;
import Shipping.shipment_dao;
import Users.Session;
import Users.UserRole;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public class ShipmentsScreen {

    private final shipment_dao dao = new shipment_dao();
    private final PickupService pickupService = new PickupService();
    private final PickupManager invoker = new PickupManager();

    private final ObservableList<shipment> all = FXCollections.observableArrayList();
    private final FilteredList<shipment> rows = new FilteredList<>(all, s -> true);
    private final TableView<shipment> table = new TableView<>(rows);

    private final TextField search = new TextField();
    private final CheckBox mineOnly = new CheckBox("Only my shipments");
    private final ComboBox<DispatchDAO.StaffMember> staffBox = new ComboBox<>();
    private final Label message = new Label();

    // shipmentId -> its latest pickup that is not cancelled
    private Map<Integer, Pickup> pickupOf = new HashMap<>();
    // shipmentId -> the dispatcher responsible for it
    private Map<Integer, Dispatch> assignments = new HashMap<>();

    public void show(Stage stage) {
        boolean isAdmin = Session.get().getRole() == UserRole.ADMIN;

        Label title = new Label("All Shipments");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        search.setPromptText("Search by ID, tracking number, sender or receiver");
        search.setPrefWidth(380);
        search.textProperty().addListener((o, a, text) -> applyFilter());
        mineOnly.selectedProperty().addListener((o, a, on) -> applyFilter());

        Button scheduleBtn = new Button("Schedule pickup for selected");
        scheduleBtn.setOnAction(e -> schedulePickup(stage));
        Button refreshBtn = new Button("Refresh");
        refreshBtn.setOnAction(e -> reload());
        Button advanceStatusBtn = new Button("Advance Shipment Status");
        advanceStatusBtn.setOnAction(e -> advanceShipmentStatus());

        HBox top = new HBox(10, search, scheduleBtn, refreshBtn);

        if (!isAdmin) {
            top.getChildren().add(advanceStatusBtn);
        }
        if (!isAdmin) {
            top.getChildren().add(mineOnly);
        }

        message.setWrapText(true);

        table.setPlaceholder(new Label("No shipments"));
        table.getColumns().add(col("ID", s -> String.valueOf(s.getId()), 60));
        table.getColumns().add(col("Tracking", shipment::getTrackingNumber, 120));
        table.getColumns().add(col("Sender", shipment::getSenderName, 130));
        table.getColumns().add(col("Receiver", shipment::getRecieverName, 130));
        table.getColumns().add(col("Status", shipment::getStatus, 90));
        table.getColumns().add(col("Pickup", s -> pickupLabel(pickupOf.get(s.getId())), 100));
        table.getColumns().add(col("Responsible", s -> responsible(s.getId()), 140));
        table.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                schedulePickup(stage);
            }
        });
        VBox.setVgrow(table, Priority.ALWAYS);

        Button back = new Button("Back");
        back.setOnAction(e -> {
            if (isAdmin) {
                new AdminDashboard().show(stage);
            } else {
                new DispatchDashboard().show(stage);
            }
        });

        VBox root = new VBox(12, title, top);
        if (isAdmin) {
            staffBox.setPromptText("Choose dispatcher");
            staffBox.setPrefWidth(260);
            Button assignBtn = new Button("Assign dispatcher to selected shipment");
            assignBtn.setOnAction(e -> assign());
            root.getChildren().add(new HBox(10, new Label("Dispatcher"), staffBox, assignBtn));
        }
        root.getChildren().addAll(message, table, back);
        root.setPadding(new Insets(16));

        reload();

        stage.setTitle("All Shipments");
        stage.setScene(new Scene(root, 1000, 680));
        stage.show();
    }

    private void reload() {
        pickupOf = new HashMap<>();
        for (Pickup p : pickupService.getAllPickups()) {
            if (!p.getStatus().equals("CANCELLED")) {
                pickupOf.put(p.getShipmentId(), p);
            }
        }
        assignments = pickupService.getAssignments();
        all.setAll(dao.getAllShipments());

        DispatchDAO.StaffMember chosen = staffBox.getValue();
        staffBox.getItems().setAll(pickupService.getAssignableStaff());
        if (chosen != null) {
            staffBox.getItems().stream().filter(s -> s.id() == chosen.id()).findFirst().ifPresent(staffBox::setValue);
        }
        applyFilter();
    }

    private void applyFilter() {
        String q = search.getText() == null ? "" : search.getText().trim().toLowerCase();
        boolean mine = mineOnly.isSelected();
        rows.setPredicate(s -> {
            boolean matches = q.isEmpty()
                    || String.valueOf(s.getId()).equals(q)
                    || contains(s.getTrackingNumber(), q)
                    || contains(s.getSenderName(), q)
                    || contains(s.getRecieverName(), q);
            if (!matches) {
                return false;
            }
            if (!mine) {
                return true;
            }
            Dispatch d = assignments.get(s.getId());
            return d != null && d.getStaffId() == Session.get().getId();
        });
    }

    private String responsible(int shipmentId) {
        Dispatch d = assignments.get(shipmentId);
        return d == null ? "-" : d.getStaffName();
    }

    private static String pickupLabel(Pickup p) {
        if (p == null) {
            return "None";
        }
        return switch (p.getStatus()) {
            case "SCHEDULED" -> "Scheduled";
            case "CONFIRMED" -> "Confirmed";
            case "COMPLETED" -> "Picked up";
            default -> p.getStatus();
        };
    }

    private void assign() {
        shipment selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Select a shipment first");
            return;
        }
        DispatchDAO.StaffMember staff = staffBox.getValue();
        if (staff == null) {
            showError("Choose a dispatcher first");
            return;
        }
        try {
            invoker.executeCommand(new AssignShipmentCommand(pickupService, selected.getId(), staff));
            showOk("Shipment #" + selected.getId() + " assigned to " + staff.name());
            reload();
        } catch (PickupValidationException ex) {
            showError(ex.getMessage());
        }
    }

    private void advanceShipmentStatus() {

        shipment selected =
                table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showError("Select a shipment first.");
            return;
        }

        // Check that this shipment belongs to current dispatcher
        Dispatch assignment = assignments.get(selected.getId());

//        if (assignment == null ||
//                assignment.getStaffId() != Session.get().getId()) {
//            showError("You can only update shipments assigned to you.");
//            return;
//        }

        String currentStatus = selected.getStatus() == null
                ? ""
                : selected.getStatus().trim()
                .toUpperCase()
                .replace(" ", "_")
                .replace("-", "_");

        String nextStatus;
        String description;

        switch (currentStatus) {

            case "PICKED_UP":
                nextStatus = "IN_TRANSIT";
                description = "Shipment is now in transit.";
                break;

            case "IN_TRANSIT":
                nextStatus = "OUT_FOR_DELIVERY";
                description = "Shipment is out for delivery.";
                break;

            case "OUT_FOR_DELIVERY":
                nextStatus = "DELIVERED";
                description = "Shipment has been delivered successfully.";
                break;

            default:
                showError("This shipment is not ready for the next status.");
                return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Update Shipment Status");
        confirmation.setHeaderText("Move shipment to " + nextStatus + "?");
        confirmation.setContentText(
                "Tracking Number: " + selected.getTrackingNumber()
        );

        if (confirmation.showAndWait().orElse(null) !=
                javafx.scene.control.ButtonType.OK) {
            return;
        }

        boolean updated = dao.updateShipmentStatus(
                selected.getId(),
                nextStatus,
                null,
                description
        );

        if (updated) {
            showOk("Shipment status updated to " + nextStatus);
            reload();
        } else {
            showError("Could not update shipment status. Check its current status.");
        }
    }

    private void schedulePickup(Stage stage) {
        shipment selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            new Alert(Alert.AlertType.WARNING, "Select a shipment first").showAndWait();
            return;
        }
        new PickupScreen().show(stage, 0, selected.getId());
    }

    private void showError(String text) {
        message.setStyle("-fx-text-fill: #c62828;");
        message.setText(text);
    }

    private void showOk(String text) {
        message.setStyle("-fx-text-fill: #2e7d32;");
        message.setText(text);
    }

    private static boolean contains(String value, String q) {
        return value != null && value.toLowerCase().contains(q);
    }

    private TableColumn<shipment, String> col(String title, Function<shipment, String> getter, double width) {
        TableColumn<shipment, String> c = new TableColumn<>(title);
        c.setCellValueFactory(cd -> new SimpleStringProperty(getter.apply(cd.getValue())));
        c.setPrefWidth(width);
        return c;
    }
}