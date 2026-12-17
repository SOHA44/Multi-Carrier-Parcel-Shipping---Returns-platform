package GUI;

import Users.Session;
import Reports.ReportsScreen;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class AdminDashboard {

    public void show(Stage stage) {

        Label title = new Label("Admin Dashboard - " + Session.get().getFullName());
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        Button createStaff = new Button("Create Staff Account");
        Button users       = new Button("Manage Users");
        Button couriers    = new Button("Manage Couriers");
        Button shipments   = new Button("All Shipments");
        Button pickups     = new Button("Pickups & Dispatch");
        Button reports     = new Button("Reports");
        Button logout      = new Button("Logout");

        for (Button b : new Button[]{createStaff, users, couriers, shipments, pickups, reports, logout}) {
            b.setMaxWidth(250);
        }

        createStaff.setOnAction(e -> new CreateStaffScreen().show(stage));
        users.setOnAction(e -> comingSoon("Manage Users"));
        couriers.setOnAction(e -> new Manage_Courier().show(stage));
        shipments.setOnAction(e -> new ShipmentsScreen().show(stage));
        pickups.setOnAction(e -> new PickupScreen().show(stage));
        reports.setOnAction(e -> new ReportsScreen(false).show(stage));

        logout.setOnAction(e -> {
            Session.clear();
            try {
                new Login().start(stage);
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        });

        VBox root = new VBox(12, title, createStaff, users, couriers, shipments, pickups, reports, logout);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));

        stage.setTitle("Admin Dashboard");
        stage.setScene(new Scene(root, 1100, 800));
        stage.show();
    }

    private void comingSoon(String name) {
        new Alert(Alert.AlertType.INFORMATION, name + " - Coming soon").showAndWait();
    }
}