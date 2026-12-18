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

//import static jdk.internal.org.jline.terminal.Terminal.MouseTracking.Button;

public class DispatchDashboard {

    public void show(Stage stage) {

        Label title = new Label("Dispatch Dashboard - " + Session.get().getFullName());
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        Button shipments  = new Button("All Shipments");
        Button pickups    = new Button("Pickups");
        Button tracking   = new Button("Tracking Events");
        Button exceptions = new Button("Exceptions");
        Button claims     = new Button("Claims");
        Button audit      = new Button("Audit History");
        Button logout     = new Button("Logout");

        for (Button b : new Button[]{shipments, pickups, tracking, exceptions, claims, audit, logout}) {
            b.setMaxWidth(250);
        }

        shipments.setOnAction(e -> new ShipmentsScreen().show(stage));
        pickups.setOnAction(e -> new PickupScreen().show(stage));
        tracking.setOnAction(e -> new TrackingScreen().show(stage));
        exceptions.setOnAction(e -> comingSoon("Exceptions"));
        claims.setOnAction(e -> comingSoon("Claims"));
        audit.setOnAction(e -> new PickupScreen().show(stage, 2));
        logout.setOnAction(e -> {
            Session.clear();
            try {
                new Login().start(stage);
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        });

        VBox root = new VBox(12, title, shipments, pickups, tracking, exceptions, claims, audit, logout);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));

        stage.setTitle("Dispatch Dashboard");
        stage.setScene(new Scene(root, 1100, 800));
        stage.show();
    }

    private void comingSoon(String name) {
        new Alert(Alert.AlertType.INFORMATION, name + " - Coming soon").showAndWait();
    }
}