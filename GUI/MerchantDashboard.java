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

import java.io.IOException;

public class MerchantDashboard {

    public void show(Stage stage) {

        Label title = new Label("Merchant Dashboard - " + Session.get().getFullName());
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        Button createShipment = new Button("Create Shipment");
        Button myShipments      = new Button("My Shipments");
        Button  addressBook    = new Button(" Address Book");
        Button trackShipment    = new Button("Track Shipment");
        Button notifications = new Button("Notifications");
        Button trackRequests    = new Button("Track Customers Requests");
        Button reports         = new Button("Reports & Analytics");
        Button profile     = new Button("Profile");
        Button logout      = new Button("Logout");

        for (Button b : new Button[]{createShipment, myShipments, notifications,addressBook, trackShipment, trackRequests, reports, profile, logout}) {
            b.setMaxWidth(250);
        }

        createShipment.setOnAction(e -> new ShippingApp().start(stage));
        myShipments.setOnAction(e -> comingSoon("My Shipments"));
        addressBook.setOnAction(e -> {
            try {
                AddressView.show(stage);
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        });
        notifications.setOnAction(e -> new NotificationsScreen().show(stage));
        trackShipment.setOnAction(e -> new TrackingScreen().show(stage));
        trackRequests.setOnAction(e -> new MerchantRequestsDashboard(stage).show());
        reports.setOnAction(e -> new ReportsScreen(true).show(stage));
        profile.setOnAction(e -> {
            try {
                new Profile().start(stage);
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        });


        logout.setOnAction(e -> {
            Session.clear();
            try {
                new Login().start(stage);
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        });

        VBox root = new VBox(12, title, createShipment, myShipments, addressBook, trackShipment, trackRequests,notifications, reports, profile,logout);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));

        stage.setTitle("Merchant Dashboard");
        stage.setScene(new Scene(root, 1100, 800));
        stage.show();
    }

    private void comingSoon(String name) {
        new Alert(Alert.AlertType.INFORMATION, name + " - Coming soon").showAndWait();
    }
}