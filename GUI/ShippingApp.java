package GUI;

import Couriers.Courier;
import Couriers.Courier_Factory;
import Shipping.Economy_Shipping;
import Shipping.Express_Shipping;
import Shipping.Fragile_Service;
import Shipping.Insurance_Service;
import Shipping.Shipping_Context;
import Shipping.Shipping_Services;
import Shipping.Shipping_Strategy;
import Shipping.Standard_Shipping;
import Shipping.basic_shipping;
import Shipping.shipment;
import Shipping.shipment_builder_implementation;
import Shipping.shipment_director;

import Users.Session;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;


import Users.User;
import static Users.UserPermission.*;

public class ShippingApp extends Application {

    private static final String CURRENCY = "EGP";

    // Strategy pattern: shipping type -> pricing strategy
    private final Map<String, Shipping_Strategy> strategies = new LinkedHashMap<>();
    private final ObservableList<Row> rows = FXCollections.observableArrayList();
    private int nextId = 1;

    private final TextField senderField = new TextField();
    private final TextField receiverField = new TextField();
    private final TextField addressField = new TextField();
    private final TextField descField = new TextField();
    private final TextField weightField = new TextField();
    private final TextField distanceField = new TextField();

    private final ComboBox<String> typeBox = new ComboBox<>();
    private final ComboBox<String> courierBox = new ComboBox<>();
    private final CheckBox fragileBox = new CheckBox("Fragile handling (+15)");
    private final CheckBox insuranceBox = new CheckBox("Insurance (+20)");

    private final Label serviceLabel = new Label("-");
    private final Label daysLabel = new Label("-");
    private final Label priceLabel = new Label("-");
    private final Label errorLabel = new Label();

    // What the table shows for each created shipment
    private record Row(int id, String sender, String receiver, String courier,
                       String service, String cost, String days) {}

    // Price + delivery time for one combination of options
    private record Quote(Shipping_Services services, int days) {}

    private User currentUser;


    @Override
    public void start(Stage stage) {
        showShippingScreen(stage);
    }

    // ---------------------------------------------------------------- form

    private VBox buildForm() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        ColumnConstraints labels = new ColumnConstraints();
        ColumnConstraints fields = new ColumnConstraints();
        fields.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(labels, fields);

        int r = 0;
        grid.addRow(r++, new Label("Sender"), senderField);
        grid.addRow(r++, new Label("Receiver"), receiverField);
        grid.addRow(r++, new Label("Address"), addressField);
        grid.addRow(r++, new Label("Description"), descField);
        grid.addRow(r++, new Label("Weight (kg)"), weightField);
        grid.addRow(r++, new Label("Distance (km)"), distanceField);
        grid.addRow(r++, new Label("Shipping type"), typeBox);
        grid.addRow(r++, new Label("Courier"), courierBox);
        grid.add(fragileBox, 1, r++);
        grid.add(insuranceBox, 1, r++);

        errorLabel.setStyle("-fx-text-fill: #c62828;");
        errorLabel.setWrapText(true);

        Button createBtn = new Button("Create shipment");
        createBtn.setDefaultButton(true);
        createBtn.setOnAction(e -> createShipment());
        Button clearBtn = new Button("Clear");
        clearBtn.setOnAction(e -> clearForm());

        VBox box = new VBox(12, new Label("Shipment details"), grid, errorLabel,
                new HBox(10, createBtn, clearBtn));
        box.getChildren().get(0).setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        box.setPadding(new Insets(14));
        box.setStyle("-fx-border-color: #cccccc; -fx-border-radius: 6; -fx-background-radius: 6;");
        return box;
    }

    // ------------------------------------------------------------- preview

    private VBox buildPreview() {
        Label head = new Label("Price summary");
        head.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        serviceLabel.setWrapText(true);
        priceLabel.setStyle("-fx-font-size: 26px; -fx-font-weight: bold;");

        VBox box = new VBox(8, head,
                new Label("Service:"), serviceLabel,
                new Label("Estimated delivery:"), daysLabel,
                new Label("Total cost:"), priceLabel);
        box.setPadding(new Insets(14));
        box.setPrefWidth(280);
        box.setAlignment(Pos.TOP_LEFT);
        box.setStyle("-fx-border-color: #cccccc; -fx-border-radius: 6; -fx-background-radius: 6;");
        return box;
    }

    /** Strategy + Decorator patterns: build the priced service for the chosen options. */
    private Quote quote(double weight, double distance) {
        Shipping_Strategy strategy = strategies.get(typeBox.getValue());
        Shipping_Services svc = new basic_shipping(strategy, weight, distance);
        if (fragileBox.isSelected()) {
            svc = new Fragile_Service(svc);
        }
        if (insuranceBox.isSelected()) {
            svc = new Insurance_Service(svc);
        }
        int days = new Shipping_Context(strategy).get_delivery_days();
        return new Quote(svc, days);
    }

    private void updatePreview() {
        try {
            double w = parse(weightField);
            double d = parse(distanceField);
            if (w <= 0 || d <= 0) {
                throw new NumberFormatException();
            }
            Quote q = quote(w, d);
            serviceLabel.setText(q.services().get_description());
            daysLabel.setText(q.days() + (q.days() == 1 ? " day" : " days"));
            priceLabel.setText(money(q.services().get_cost()));
        } catch (NumberFormatException ex) {
            serviceLabel.setText("-");
            daysLabel.setText("-");
            priceLabel.setText("-");
        }
    }

    // --------------------------------------------------------------- table

    private TableView<Row> buildTable() {
        TableView<Row> table = new TableView<>(rows);
        table.setPrefHeight(220);
        table.setPlaceholder(new Label("No shipments yet"));
        table.getColumns().add(col("ID", r -> String.valueOf(r.id()), 50));
        table.getColumns().add(col("Sender", Row::sender, 120));
        table.getColumns().add(col("Receiver", Row::receiver, 120));
        table.getColumns().add(col("Courier", Row::courier, 90));
        table.getColumns().add(col("Service", Row::service, 300));
        table.getColumns().add(col("Days", Row::days, 70));
        table.getColumns().add(col("Cost", Row::cost, 110));
        return table;
    }

    private TableColumn<Row, String> col(String title, Function<Row, String> getter, double width) {
        TableColumn<Row, String> c = new TableColumn<>(title);
        c.setCellValueFactory(cd -> new SimpleStringProperty(getter.apply(cd.getValue())));
        c.setPrefWidth(width);
        return c;
    }

    // ------------------------------------------------------------- actions

    private void createShipment() {
        errorLabel.setText("");
        try {
            double w = parse(weightField);
            double d = parse(distanceField);

            // Builder pattern: the director validates and assembles the shipment
            shipment_director director = new shipment_director();
            director.setshipment(new shipment_builder_implementation());
            director.construct_shipment(senderField.getText(), receiverField.getText(),
                    addressField.getText(), w, d, descField.getText());
            shipment s = director.getshipment();
            s.setId(nextId);

            Quote q = quote(s.getWeight(), s.getDistance());

            // Factory pattern: get the courier object by name
            Courier courier = new Courier_Factory().create_courier(courierBox.getValue());
            if (courier == null) {
                errorLabel.setText("Unknown courier: " + courierBox.getValue());
                return;
            }
            courier.shipparcel();

            rows.add(new Row(s.getId(), s.getSenderName(), s.getRecieverName(),
                    courier.get_courier_name(), q.services().get_description(),
                    q.days() + "", money(q.services().get_cost())));
            nextId++;

            Alert ok = new Alert(Alert.AlertType.INFORMATION);
            ok.setTitle("Shipment created");
            ok.setHeaderText("Shipment #" + s.getId() + " sent with " + courier.get_courier_name());
            ok.setContentText(q.services().get_description() + "\nDelivery in " + q.days()
                    + " day(s)\nTotal: " + money(q.services().get_cost()));
            ok.showAndWait();
            clearForm();
        } catch (NumberFormatException ex) {
            errorLabel.setText("Weight and distance must be valid numbers.");
        } catch (IllegalArgumentException ex) {
            // Messages come from the validation inside the shipment class
            errorLabel.setText(ex.getMessage());
        }
    }

    private void clearForm() {
        senderField.clear();
        receiverField.clear();
        addressField.clear();
        descField.clear();
        weightField.clear();
        distanceField.clear();
        fragileBox.setSelected(false);
        insuranceBox.setSelected(false);
        errorLabel.setText("");
    }

    private static double parse(TextField f) {
        return Double.parseDouble(f.getText().trim().replace(',', '.'));
    }

    private static String money(double v) {
        return String.format("%.2f %s", v, CURRENCY);
    }

    public static void main(String[] args) {
        launch(args);
    }



    public void showShippingScreen(Stage stage) {
        this.currentUser = Session.get();

        strategies.put("Economy", new Economy_Shipping());
        strategies.put("Standard", new Standard_Shipping());
        strategies.put("Express", new Express_Shipping());

        typeBox.getItems().addAll(strategies.keySet());
        typeBox.setValue("Standard");
        courierBox.getItems().addAll("DHL", "Aramex", "Bosta", "FedEx");
        courierBox.setValue("DHL");
        typeBox.setMaxWidth(Double.MAX_VALUE);
        courierBox.setMaxWidth(Double.MAX_VALUE);

        senderField.setPromptText("Sender name");
        receiverField.setPromptText("Receiver name");
        addressField.setPromptText("Delivery address");
        descField.setPromptText("What is inside the parcel?");
        weightField.setPromptText("kg");
        distanceField.setPromptText("km");

        weightField.textProperty().addListener((o, a, b) -> updatePreview());
        distanceField.textProperty().addListener((o, a, b) -> updatePreview());
        typeBox.valueProperty().addListener((o, a, b) -> updatePreview());
        fragileBox.selectedProperty().addListener((o, a, b) -> updatePreview());
        insuranceBox.selectedProperty().addListener((o, a, b) -> updatePreview());

        Label title = new Label("Multi-Carrier Parcel Shipping");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
        VBox header = new VBox(title);
        header.setPadding(new Insets(0, 0, 12, 0));

        HBox center = new HBox(16, buildForm(), buildPreview());
        HBox.setHgrow(center.getChildren().get(0), Priority.ALWAYS);

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(16));
        root.setTop(header);
        root.setCenter(center);
        root.setBottom(buildTable());
        BorderPane.setMargin(root.getBottom(), new Insets(16, 0, 0, 0));

        if (currentUser != null) {
            senderField.setText(currentUser.getFullName());
        }

        stage.setTitle("Parcel Shipping" + (currentUser != null ? " - " + currentUser.getFullName() : ""));
        stage.setScene(new Scene(root, 960, 700));
        stage.show();
        updatePreview();
    }
    }
