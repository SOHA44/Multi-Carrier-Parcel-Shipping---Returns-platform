package GUI;

import Shipping.Couriers_Factory.Courier;
import Shipping.Couriers_Factory.Courier_Factory;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import javafx.stage.Stage;

public class Manage_Courier {

    private TableView<Courier> courierTable;

    private ObservableList<Courier> couriers =
            FXCollections.observableArrayList();

    private Courier_Factory factory = new Courier_Factory();

    // Display the screen
    public void show(Stage stage) {

        // Add default couriers
        couriers.clear();

        couriers.add(factory.create_courier("DHL"));
        couriers.add(factory.create_courier("Aramex"));
        couriers.add(factory.create_courier("Bosta"));
        couriers.add(factory.create_courier("FedEX"));

        // Main layout
        VBox root = new VBox(20);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.TOP_CENTER);
        root.setStyle("-fx-background-color: #F4F7FC;");

        // Title
        Label title = new Label("Manage Courier Companies");
        title.setFont(Font.font("Arial", 26));
        title.setTextFill(Color.web("#7FA2D3"));

        // Create table
        courierTable = new TableView<>();

        TableColumn<Courier, String> nameColumn =
                new TableColumn<>("Courier Name");

        nameColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().get_courier_name()
                )
        );

        TableColumn<Courier, String> costColumn =
                new TableColumn<>("Shipping Cost");

        costColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        String.valueOf(data.getValue().cost())
                )
        );

        nameColumn.setPrefWidth(300);
        costColumn.setPrefWidth(300);

        courierTable.getColumns().add(nameColumn);
        courierTable.getColumns().add(costColumn);

        courierTable.setItems(couriers);

        courierTable.setPrefHeight(300);
        courierTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        // Buttons
        Button deleteButton = new Button("Delete Courier");
        Button refreshButton = new Button("Refresh");
        Button backButton = new Button("Back");

        // Button styling
        String buttonStyle =
                "-fx-background-color: #7FA2D3;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 10 20;";

        deleteButton.setStyle(buttonStyle);
        refreshButton.setStyle(buttonStyle);
        backButton.setStyle(buttonStyle);

        // Button actions

        deleteButton.setOnAction(e -> deleteCourier());

        refreshButton.setOnAction(e -> getAllCouriers());

        backButton.setOnAction(e -> stage.close());

        // Buttons layout
        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);

        buttonBox.getChildren().addAll(
                deleteButton,
                refreshButton,
                backButton
        );

        // Add components
        root.getChildren().addAll(
                title,
                courierTable,
                buttonBox
        );

        // Scene
        Scene scene = new Scene(root, 750, 500);

        stage.setTitle("Manage Couriers");
        stage.setScene(scene);
        stage.show();
    }

    // Get all couriers
    public void getAllCouriers() {

        courierTable.refresh();
    }

    // Delete courier
    private void deleteCourier() {

        Courier selectedCourier =
                courierTable.getSelectionModel().getSelectedItem();

        if (selectedCourier == null) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Please select a courier first!"
            );

            return;
        }

        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        confirmation.setTitle("Delete Courier");
        confirmation.setHeaderText("Delete Courier Company");

        confirmation.setContentText(
                "Are you sure you want to delete "
                        + selectedCourier.get_courier_name() + "?"
        );

        confirmation.showAndWait().ifPresent(response -> {

            if (response == ButtonType.OK) {

                couriers.remove(selectedCourier);

                showAlert(
                        Alert.AlertType.INFORMATION,
                        "Courier deleted successfully!"
                );
            }
        });
    }

    // Display alert
    private void showAlert(Alert.AlertType type, String message) {

        Alert alert = new Alert(type);

        alert.setTitle("Courier Management");
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}