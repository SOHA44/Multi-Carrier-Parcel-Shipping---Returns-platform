package GUI;

import Users.Session;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;

public class CustomerDashboard {

    public void show(Stage stage) {

        Label title = new Label("Customer Dashboard - " + Session.get().getFullName());
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");


        Button track         = new Button("Track Shipment");
        Button notifications = new Button("Notifications");
        Button returns       = new Button("Start Return");
        Button addresses     = new Button("Address Book");
        Button profile     = new Button("Profile");
        Button logout        = new Button("Logout");

        for (Button b : new Button[]{track, notifications, returns, addresses, profile, logout}){
            b.setMaxWidth(250);
        }

        track.setOnAction(e -> new TrackingScreen().show(stage));
        notifications.setOnAction(e -> new NotificationsScreen().show(stage));
        returns.setOnAction(e -> {
            CustomerRequestsDashboard menu = new CustomerRequestsDashboard(stage);
            menu.show();
        });

        addresses.setOnAction(e -> {
            try {
                AddressView.show(stage);
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        });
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

        VBox root = new VBox(12, title, track, notifications, returns, addresses,profile, logout);        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));

        stage.setTitle("Customer Dashboard");
        stage.setScene(new Scene(root, 1100, 800));
        stage.show();
    }

    private void comingSoon(String name) {
        new Alert(Alert.AlertType.INFORMATION, name + " - Coming soon").showAndWait();
    }
}