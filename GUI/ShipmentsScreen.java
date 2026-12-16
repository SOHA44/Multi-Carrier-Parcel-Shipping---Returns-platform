package GUI;

import Pickup.PickupService;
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
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.Map;
import java.util.function.Function;

public class ShipmentsScreen {

    private final shipment_dao dao = new shipment_dao();
    private final PickupService pickupService = new PickupService();
    private Map<Integer, String> pickupStatus = Map.of();
    private final ObservableList<shipment> all = FXCollections.observableArrayList();
    private final FilteredList<shipment> rows = new FilteredList<>(all, s -> true);
    private final TableView<shipment> table = new TableView<>(rows);

    public void show(Stage stage) {
        Label title = new Label("All Shipments");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        TextField search = new TextField();
        search.setPromptText("Search by ID, tracking number, sender or receiver");
        search.setPrefWidth(380);
        search.textProperty().addListener((o, a, text) -> {
            String q = text == null ? "" : text.trim().toLowerCase();
            rows.setPredicate(s -> q.isEmpty()
                    || String.valueOf(s.getId()).equals(q)
                    || contains(s.getTrackingNumber(), q)
                    || contains(s.getSenderName(), q)
                    || contains(s.getRecieverName(), q));
        });

        Button scheduleBtn = new Button("Schedule pickup for selected");
        scheduleBtn.setOnAction(e -> schedulePickup(stage));
        Button refreshBtn = new Button("Refresh");
        refreshBtn.setOnAction(e -> reload());

        table.setPlaceholder(new Label("No shipments"));
        table.getColumns().add(col("ID", s -> String.valueOf(s.getId()), 60));
        table.getColumns().add(col("Tracking", shipment::getTrackingNumber, 130));
        table.getColumns().add(col("Sender", shipment::getSenderName, 160));
        table.getColumns().add(col("Receiver", shipment::getRecieverName, 160));
        table.getColumns().add(col("Delivery address", shipment::getDeliveryAddress, 220));
        table.getColumns().add(col("Status", shipment::getStatus, 100));
        table.getColumns().add(col("Pickup", s -> pickupLabel(pickupStatus.get(s.getId())), 110));
        table.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                schedulePickup(stage);
            }
        });
        VBox.setVgrow(table, Priority.ALWAYS);

        Button back = new Button("Back");
        back.setOnAction(e -> {
            if (Session.get().getRole() == UserRole.ADMIN) {
                new AdminDashboard().show(stage);
            } else {
                new DispatchDashboard().show(stage);
            }
        });

        reload();

        VBox root = new VBox(12, title, new HBox(10, search, scheduleBtn, refreshBtn), table, back);
        root.setPadding(new Insets(16));
        stage.setTitle("All Shipments");
        stage.setScene(new Scene(root, 960, 680));
        stage.show();
    }

    private void reload() {
        pickupStatus = pickupService.getPickupStatusByShipment();
        all.setAll(dao.getAllShipments());
    }

    private static String pickupLabel(String status) {
        if (status == null) {
            return "None";
        }
        return switch (status) {
            case "SCHEDULED" -> "Scheduled";
            case "CONFIRMED" -> "Confirmed";
            case "COMPLETED" -> "Picked up";
            default -> status;
        };
    }

    private void schedulePickup(Stage stage) {
        shipment selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            new Alert(Alert.AlertType.WARNING, "Select a shipment first").showAndWait();
            return;
        }
        new PickupScreen().show(stage, 0, selected.getId());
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