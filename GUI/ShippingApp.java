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
import Shipping.shipment_dao;
import Users.Session;
import Users.UserRole;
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
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;


import Users.User;
import static Users.UserPermission.*;
import Shipping.ConsolidatedShipment;
import javafx.scene.control.SelectionMode;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.control.Control;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
public class ShippingApp extends Application {
    private final shipment_dao shipmentDao = new shipment_dao();
    private static final String CURRENCY = "EGP";

    // Strategy pattern: shipping type -> pricing strategy
    private final Map<String, Shipping_Strategy> strategies = new LinkedHashMap<>();
    private final ObservableList<Row> rows =
            FXCollections.observableArrayList();

    private final ObservableList<shipment> shipments =
            FXCollections.observableArrayList();
    private final ObservableList<ConsolidatedShipment> consolidatedShipments =
            FXCollections.observableArrayList();

    private TableView<Row> shipmentTable;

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
    private final Button createBtn = new Button("Create Shipment");
    private final Button clearBtn = new Button("Clear");
    private final Button labelBtn = new Button("Generate Label");
    private final Button duplicateBtn = new Button("Duplicate");
    private final Button consolidateBtn = new Button("Consolidate");

    // What the table shows for each created shipment
    private record Row(int id, String sender, String receiver, String courier,
                       String service, String cost, String days, String deliveryDate) {}

    // Price + delivery time for one combination of options
    private record Quote(Shipping_Services services, int days) {}

    private User currentUser;


    @Override
    public void start(Stage stage) {
        showShippingScreen(stage);
    }

    // form

    private VBox buildForm() {
        Label title = new Label("Create New Shipment");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #172D50;");

        Label subtitle = new Label("Enter sender, receiver and parcel information");
        subtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: #718096;");

        Label senderSection = new Label("SENDER & RECEIVER DETAILS");
        senderSection.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #3973B9;");

        Label parcelSection = new Label("PARCEL DETAILS");
        parcelSection.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #3973B9;");

        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(13);

        ColumnConstraints labels = new ColumnConstraints();
        labels.setMinWidth(125);

        ColumnConstraints fields = new ColumnConstraints();
        fields.setHgrow(Priority.ALWAYS);

        grid.getColumnConstraints().addAll(labels, fields);

        int r = 0;

        grid.add(senderSection, 0, r++, 2, 1);
        grid.addRow(r++, new Label("Sender name"), senderField);
        grid.addRow(r++, new Label("Receiver name"), receiverField);
        grid.addRow(r++, new Label("Delivery address"), addressField);

        grid.add(new Separator(), 0, r++, 2, 1);

        grid.add(parcelSection, 0, r++, 2, 1);
        grid.addRow(r++, new Label("Description"), descField);
        grid.addRow(r++, new Label("Weight (kg)"), weightField);
        grid.addRow(r++, new Label("Distance (km)"), distanceField);
        grid.addRow(r++, new Label("Shipping type"), typeBox);
        grid.addRow(r++, new Label("Courier"), courierBox);

        fragileBox.setStyle("-fx-text-fill: #34445C;");
        insuranceBox.setStyle("-fx-text-fill: #34445C;");

        VBox options = new VBox(10, fragileBox, insuranceBox);
        grid.add(options, 1, r++);

        for (Control control : new Control[]{
                senderField, receiverField, addressField,
                descField, weightField, distanceField,
                typeBox, courierBox
        }) {
            control.setStyle(
                    "-fx-background-color: #F7F9FC;" +
                            "-fx-border-color: #DCE4EF;" +
                            "-fx-border-radius: 7;" +
                            "-fx-background-radius: 7;" +
                            "-fx-padding: 9;" +
                            "-fx-font-size: 13px;"
            );
        }

        errorLabel.setStyle("-fx-text-fill: #D32F2F; -fx-font-size: 12px;");
        errorLabel.setWrapText(true);

//        Button createBtn = new Button("Create Shipment");
        createBtn.setDefaultButton(true);
        createBtn.setOnAction(e -> reviewShipment());
        createBtn.setStyle(
                "-fx-background-color: #2463B5;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 7;" +
                        "-fx-padding: 10 18;"
        );

//        Button clearBtn = new Button("Clear");
        clearBtn.setOnAction(e -> clearForm());
        clearBtn.setStyle(
                "-fx-background-color: #E9EEF5;" +
                        "-fx-text-fill: #34445C;" +
                        "-fx-background-radius: 7;" +
                        "-fx-padding: 10 18;"
        );

//        Button labelBtn = new Button("Generate Label");
        labelBtn.setOnAction(e -> generateShippingLabel());
        labelBtn.setStyle(
                "-fx-background-color: #E5F0FF;" +
                        "-fx-text-fill: #2463B5;" +
                        "-fx-background-radius: 7;" +
                        "-fx-padding: 10 18;"
        );

//        Button duplicateBtn = new Button("Duplicate");
        duplicateBtn.setOnAction(e -> duplicateShipment());
        duplicateBtn.setStyle(
                "-fx-background-color: #E9EEF5;" +
                        "-fx-text-fill: #34445C;" +
                        "-fx-background-radius: 7;" +
                        "-fx-padding: 10 18;"
        );

//        Button consolidateBtn = new Button("Consolidate");
        consolidateBtn.setOnAction(e -> consolidateParcels());
        consolidateBtn.setStyle(
                "-fx-background-color: #E9EEF5;" +
                        "-fx-text-fill: #34445C;" +
                        "-fx-background-radius: 7;" +
                        "-fx-padding: 10 18;"
        );

        HBox buttons = new HBox(10, createBtn, clearBtn);

        VBox box = new VBox(
                15,
                title,
                subtitle,
                new Separator(),
                grid,
                errorLabel,
                new Separator(),
                buttons
        );

        box.setPadding(new Insets(22));
        box.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: #E1E8F0;" +
                        "-fx-border-radius: 12;"
        );

        return box;
    }

    // preview

    private VBox buildPreview() {
        Label head = new Label("Price Summary");
        head.setStyle(
                "-fx-font-size: 19px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #172D50;"
        );

        Label description = new Label("Your shipment estimate");
        description.setStyle("-fx-text-fill: #718096; -fx-font-size: 12px;");

        Label serviceTitle = new Label("SELECTED SERVICE");
        serviceTitle.setStyle("-fx-text-fill: #718096; -fx-font-size: 10px; -fx-font-weight: bold;");

        serviceLabel.setWrapText(true);
        serviceLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #26364D; -fx-font-weight: bold;");

        Label deliveryTitle = new Label("ESTIMATED DELIVERY");
        deliveryTitle.setStyle("-fx-text-fill: #718096; -fx-font-size: 10px; -fx-font-weight: bold;");

        daysLabel.setStyle("-fx-font-size: 15px; -fx-text-fill: #26364D;");

        Label costTitle = new Label("TOTAL COST");
        costTitle.setStyle("-fx-text-fill: #718096; -fx-font-size: 10px; -fx-font-weight: bold;");

        priceLabel.setStyle(
                "-fx-font-size: 27px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #2463B5;"
        );

        VBox box = new VBox(
                15,
                head,
                description,
                new Separator(),
                serviceTitle,
                serviceLabel,
                new Separator(),
                deliveryTitle,
                daysLabel,
                new Separator(),
                costTitle,
                priceLabel
        );

        box.setPadding(new Insets(22));
        box.setPrefWidth(280);
        box.setMinWidth(250);
        box.setAlignment(Pos.TOP_LEFT);
        box.setStyle(
                "-fx-background-color: #EAF1FC;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: #D5E2F3;" +
                        "-fx-border-radius: 12;"
        );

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

    //  table

    private TableView<Row> buildTable() {
        shipmentTable = new TableView<>(rows);

        shipmentTable.getSelectionModel()
                .setSelectionMode(SelectionMode.MULTIPLE);

        shipmentTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        shipmentTable.setPrefHeight(250);
        shipmentTable.setMinHeight(200);

        shipmentTable.setPlaceholder(
                new Label("No shipments created yet")
        );

        shipmentTable.getColumns().add(col("ID", r -> String.valueOf(r.id()), 60));
        shipmentTable.getColumns().add(col("Sender", Row::sender, 120));
        shipmentTable.getColumns().add(col("Receiver", Row::receiver, 120));
        shipmentTable.getColumns().add(col("Courier", Row::courier, 100));
        shipmentTable.getColumns().add(col("Service", Row::service, 200));
        shipmentTable.getColumns().add(col("Days", Row::days, 80));
        shipmentTable.getColumns().add(col("Delivery Date", Row::deliveryDate, 120));
        shipmentTable.getColumns().add(col("Cost", Row::cost, 110));

        shipmentTable.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: #E1E8F0;" +
                        "-fx-border-radius: 10;"
        );

        return shipmentTable;
    }

    private TableColumn<Row, String> col(String title, Function<Row, String> getter, double width) {
        TableColumn<Row, String> c = new TableColumn<>(title);
        c.setCellValueFactory(cd -> new SimpleStringProperty(getter.apply(cd.getValue())));
        c.setPrefWidth(width);
        return c;
    }

    //  actions

    private void reviewShipment() {

        errorLabel.setText("");

        try {

            // 1. Read form values
            double w = parse(weightField);
            double d = parse(distanceField);

            if (w <= 0 || d <= 0) {
                errorLabel.setText("Weight and distance must be greater than zero.");
                return;
            }

            // 2. Build shipment using Builder Pattern
            shipment_director director = new shipment_director();

            director.setshipment(new shipment_builder_implementation());

            director.construct_shipment(
                    senderField.getText(),
                    receiverField.getText(),
                    addressField.getText(),
                    w,
                    d,
                    descField.getText()
            );

            shipment s = director.getshipment();

            // 3. Calculate price and delivery days
            // Strategy + Decorator Patterns
            Quote q = quote(s.getWeight(), s.getDistance());

            int days = q.days();

            LocalDate deliveryDate = LocalDate.now().plusDays(days);

            // 4. Create courier using Factory Pattern
            Courier courier = new Courier_Factory()
                    .create_courier(courierBox.getValue());

            if (courier == null) {
                errorLabel.setText("Please select a valid courier.");
                return;
            }

            // 5. Assign shipment information
            s.setDeliveryDays(days);
            s.setDeliveryDate(deliveryDate);
            s.setStatus("Pending");

            s.setCourier(courier);
            s.setCost((float) q.services().get_cost());
// Save shipping strategy and extra services
            s.setShippingType(typeBox.getValue());
            s.setFragile(fragileBox.isSelected());
            s.setInsurance(insuranceBox.isSelected());
            s.setServiceDescription(q.services().get_description());
            // 6. Prepare shipment summary
            String summary =
                    "SHIPMENT SUMMARY\n\n" +

                            "Shipment ID: Assigned automatically after confirmation\n\n" +

                            "SENDER DETAILS\n" +
                            "Sender: " + s.getSenderName() + "\n\n" +

                            "RECEIVER DETAILS\n" +
                            "Receiver: " + s.getRecieverName() + "\n" +
                            "Address: " + s.getDeliveryAddress() + "\n\n" +

                            "PARCEL DETAILS\n" +
                            "Description: " + s.getDescription() + "\n" +
                            "Weight: " + s.getWeight() + " kg\n" +
                            "Distance: " + s.getDistance() + " km\n\n" +

                            "SHIPPING DETAILS\n" +
                            "Courier: " + courier.get_courier_name() + "\n" +
                            "Service: " + q.services().get_description() + "\n" +
                            "Delivery Days: " + days + "\n" +
                            "Estimated Delivery: " +
                            deliveryDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) +
                            "\n\n" +

                            "TOTAL COST: " +
                            money(q.services().get_cost());

            // 7. Show confirmation dialog
            Alert confirmation =
                    new Alert(Alert.AlertType.CONFIRMATION);

            confirmation.setTitle("Shipment Summary");

            confirmation.setHeaderText(
                    "Review your shipment before confirming"
            );

            confirmation.setContentText(summary);

            java.util.Optional<javafx.scene.control.ButtonType> result =
                    confirmation.showAndWait();

            // 8. Save shipment if user confirms
            if (result.isPresent() &&
                    result.get() == javafx.scene.control.ButtonType.OK) {

                boolean saved = shipmentDao.addShipment(s);

                if (!saved) {
                    errorLabel.setText(
                            "Failed to save shipment in the database."
                    );
                    return;
                }

                courier.shipparcel();

                shipments.add(s);

                rows.add(new Row(
                        s.getId(),
                        s.getSenderName(),
                        s.getRecieverName(),
                        courier.get_courier_name(),
                        q.services().get_description(),
                        money(q.services().get_cost()),
                        days + " days",
                        deliveryDate.format(
                                DateTimeFormatter.ofPattern("dd/MM/yyyy")
                        )
                ));

                Alert success =
                        new Alert(Alert.AlertType.INFORMATION);

                success.setTitle("Shipment Created");

                success.setHeaderText("Shipment created successfully!");

                success.setContentText(
                        "Shipment ID: " + s.getId() +
                                "\nDelivery Days: " + s.getDeliveryDays()
                );

                success.showAndWait();

                clearForm();
            }

        } catch (NumberFormatException ex) {

            errorLabel.setText(
                    "Weight and distance must be valid numbers."
            );

        } catch (IllegalArgumentException ex) {

            errorLabel.setText(ex.getMessage());
        }
    }
    /**
     * Load shipments saved in SQLite when the screen opens.
     *
     * The current shipments table does not store courier, service, price,
     * or estimated delivery days, so those columns display "-" for old rows.
     */
    private void loadShipments() {
        shipments.clear();
        rows.clear();

        List<shipment> savedShipments = shipmentDao.getAllShipments();

        for (shipment s : savedShipments) {

            shipments.add(s);

            String deliveryDate = s.getDeliveryDate() == null
                    ? "-"
                    : s.getDeliveryDate().format(
                    DateTimeFormatter.ofPattern("dd/MM/yyyy")
            );

            String courierName = s.getCourier() == null
                    ? "-"
                    : s.getCourier().get_courier_name();

            String service = s.getServiceDescription() == null
                    ? "-"
                    : s.getServiceDescription();

            String days = s.getDeliveryDays() + " days";

            rows.add(new Row(
                    s.getId(),
                    s.getSenderName(),
                    s.getRecieverName(),
                    courierName,
                    service,
                    money(s.getCost()),
                    days,
                    deliveryDate
            ));
        }
    }

    private void generateShippingLabel() {

        // Get selected shipment from table
        Row selectedRow = shipmentTable.getSelectionModel().getSelectedItem();

        if (selectedRow == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("No Shipment Selected");
            alert.setHeaderText("Please select a shipment first.");
            alert.showAndWait();
            return;
        }

        // Find the original shipment object
        shipment selectedShipment = shipments.stream()
                .filter(s -> s.getId() == selectedRow.id())
                .findFirst()
                .orElse(null);

        if (selectedShipment == null) {
            return;
        }

        // Generate a unique tracking number for this shipment
        String trackingNumber = String.format("TRK-%06d", selectedShipment.getId());

        // Create Shipping Label window
        Stage labelStage = new Stage();
        labelStage.setTitle("Shipping Label - " + trackingNumber);

        Label title = new Label("SHIPPING LABEL");
        title.setStyle(
                "-fx-font-size: 22px;" +
                        "-fx-font-weight: bold;"
        );

        Label tracking = new Label(
                "Tracking Number: " + trackingNumber
        );
        tracking.setStyle(
                "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;"
        );

        Label barcode = new Label(
                "|||||||||||||||||||||||||"
        );
        barcode.setStyle(
                "-fx-font-size: 25px;" +
                        "-fx-font-weight: bold;"
        );

        Label sender = new Label(
                "SENDER\n" + selectedShipment.getSenderName()
        );

        Label receiver = new Label(
                "RECEIVER\n" +
                        selectedShipment.getRecieverName() +
                        "\n" +
                        selectedShipment.getDeliveryAddress()
        );

        Label parcel = new Label(
                "PARCEL DETAILS\n" +
                        "Description: " + selectedShipment.getDescription() +
                        "\nWeight: " + selectedShipment.getWeight() + " kg" +
                        "\nDistance: " + selectedShipment.getDistance() + " km"
        );

        Label courier = new Label(
                "Courier: " + selectedRow.courier()
        );

        Label service = new Label(
                "Service: " + selectedRow.service()
        );

        VBox labelContent = new VBox(
                18,
                title,
                tracking,
                barcode,
                sender,
                receiver,
                parcel,
                courier,
                service
        );

        labelContent.setPadding(new Insets(25));
        labelContent.setAlignment(Pos.CENTER_LEFT);

        labelContent.setStyle(
                "-fx-border-color: black;" +
                        "-fx-border-width: 2;" +
                        "-fx-background-color: white;"
        );

        Scene scene = new Scene(labelContent, 420, 550);

        labelStage.setScene(scene);
        labelStage.show();
    }

    private void duplicateShipment() {

        //  Get selected row
        Row selectedRow =
                shipmentTable.getSelectionModel().getSelectedItem();

        if (selectedRow == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("No Shipment Selected");
            alert.setHeaderText("Please select a shipment to duplicate.");
            alert.showAndWait();
            return;
        }

        //  Find original shipment
        shipment originalShipment = shipments.stream()
                .filter(s -> s.getId() == selectedRow.id())
                .findFirst()
                .orElse(null);

        if (originalShipment == null) {
            return;
        }

        //  Create a copy using Prototype Pattern
        shipment copiedShipment = originalShipment.copy();

        // Reset ID and tracking number because this will be a NEW shipment
        copiedShipment.setId(0);
        copiedShipment.setTrackingNumber(null);

        //  Fill the form with copied data
        senderField.setText(copiedShipment.getSenderName());
        receiverField.setText(copiedShipment.getRecieverName());
        addressField.setText(copiedShipment.getDeliveryAddress());
        descField.setText(copiedShipment.getDescription());

        weightField.setText(
                String.valueOf(copiedShipment.getWeight())
        );

        distanceField.setText(
                String.valueOf(copiedShipment.getDistance())
        );

        //  Copy courier selection
        courierBox.setValue(
                copiedShipment.getCourier() == null
                        ? null
                        : copiedShipment.getCourier().get_courier_name()
        );

        //  Restore shipping type
        typeBox.setValue(
                copiedShipment.getShippingType() == null
                        ? "Standard"
                        : copiedShipment.getShippingType()
        );

        //  Restore Decorator services
        fragileBox.setSelected(copiedShipment.isFragile());
        insuranceBox.setSelected(copiedShipment.isInsurance());

        // Update price preview
        updatePreview();

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Shipment Duplicated");
        alert.setHeaderText("Shipment copied successfully!");
        alert.setContentText(
                "You can now edit the copied shipment and create a new one."
        );
        alert.showAndWait();
    }


    private void consolidateParcels() {

        // 1. Get selected rows
        List<Row> selectedRows =
                new ArrayList<>(
                        shipmentTable.getSelectionModel().getSelectedItems()
                );

        if (selectedRows.size() < 2) {
            new Alert(
                    Alert.AlertType.WARNING,
                    "Please select at least two shipments."
            ).showAndWait();
            return;
        }

        // 2. Get original shipment objects
        List<shipment> selectedParcels = new ArrayList<>();

        for (Row row : selectedRows) {

            shipment parcel = shipments.stream()
                    .filter(s -> s.getId() == row.id())
                    .findFirst()
                    .orElse(null);

            if (parcel == null) {
                new Alert(
                        Alert.AlertType.ERROR,
                        "Could not find shipment ID: " + row.id()
                ).showAndWait();
                return;
            }

            selectedParcels.add(parcel);
        }

        // 3. Validate sender, receiver and address
        shipment first = selectedParcels.get(0);
        Row firstRow = selectedRows.get(0);

        for (int i = 1; i < selectedParcels.size(); i++) {

            shipment current = selectedParcels.get(i);
            Row currentRow = selectedRows.get(i);

            boolean sameSender =
                    first.getSenderName().equalsIgnoreCase(
                            current.getSenderName()
                    );

            boolean sameReceiver =
                    first.getRecieverName().equalsIgnoreCase(
                            current.getRecieverName()
                    );

            boolean sameAddress =
                    first.getDeliveryAddress().equalsIgnoreCase(
                            current.getDeliveryAddress()
                    );

            boolean sameCourier =
                    firstRow.courier().equals(
                            currentRow.courier()
                    );

            if (!sameSender || !sameReceiver ||
                    !sameAddress || !sameCourier) {

                new Alert(
                        Alert.AlertType.WARNING,
                        "Selected shipments must have the same sender, receiver, address and courier."
                ).showAndWait();

                return;
            }
        }

        // 4. Create consolidated shipment
        int consolidationId = consolidatedShipments.size() + 1;

        ConsolidatedShipment consolidated =
                new ConsolidatedShipment(
                        consolidationId,
                        selectedParcels
                );

        consolidatedShipments.add(consolidated);

        // 5. Calculate total weight
        double totalWeight = consolidated.getTotalWeight();

        // 6. Display consolidation summary
        StringBuilder summary = new StringBuilder();

        summary.append("CONSOLIDATION SUMMARY\n\n");

        summary.append("Consolidation ID: CONS-")
                .append(consolidated.getId())
                .append("\n");

        summary.append("Sender: ")
                .append(first.getSenderName())
                .append("\n");

        summary.append("Receiver: ")
                .append(first.getRecieverName())
                .append("\n");

        summary.append("Address: ")
                .append(first.getDeliveryAddress())
                .append("\n");

        summary.append("Courier: ")
                .append(firstRow.courier())
                .append("\n\n");

        summary.append("PARCELS INCLUDED:\n");

        for (shipment parcel : selectedParcels) {
            summary.append("Parcel ID: ")
                    .append(parcel.getId())
                    .append(" | ")
                    .append(parcel.getDescription())
                    .append(" | ")
                    .append(parcel.getWeight())
                    .append(" kg\n");
        }

        summary.append("\nTotal parcels: ")
                .append(consolidated.getParcelCount());

        summary.append("\nTotal weight: ")
                .append(totalWeight)
                .append(" kg");

        Alert result = new Alert(Alert.AlertType.INFORMATION);

        result.setTitle("Parcels Consolidated");
        result.setHeaderText("Consolidation completed successfully!");
        result.setContentText(summary.toString());

        result.showAndWait();

        shipmentTable.getSelectionModel().clearSelection();
    }


    private void clearForm() {

        senderField.clear();
        receiverField.clear();
        addressField.clear();
        descField.clear();
        weightField.clear();
        distanceField.clear();

        typeBox.setValue("Standard");
        courierBox.setValue("DHL");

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

        senderField.setPromptText("Enter sender name");
        receiverField.setPromptText("Enter receiver name");
        addressField.setPromptText("Enter delivery address");
        descField.setPromptText("Describe the parcel contents");
        weightField.setPromptText("Enter weight in kg");
        distanceField.setPromptText("Enter distance in km");

        weightField.textProperty().addListener((o, a, b) -> updatePreview());
        distanceField.textProperty().addListener((o, a, b) -> updatePreview());
        typeBox.valueProperty().addListener((o, a, b) -> updatePreview());
        fragileBox.selectedProperty().addListener((o, a, b) -> updatePreview());
        insuranceBox.selectedProperty().addListener((o, a, b) -> updatePreview());

        // Header
        Label title = new Label("Multi-Carrier Parcel Shipping");
        title.setStyle(
                "-fx-font-size: 25px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: white;"
        );

        Label subtitle = new Label(
                "Create, manage and track your shipments in one place"
        );
        subtitle.setStyle("-fx-font-size: 13px; -fx-text-fill: #D6E2F4;");

        VBox header = new VBox(7, title, subtitle);
        header.setPadding(new Insets(22, 25, 22, 25));
        header.setStyle(
                "-fx-background-color: #172D50;" +
                        "-fx-background-radius: 12;"
        );

        Button back = new Button("Back");
        back.setStyle(
                "-fx-background-color: rgba(255,255,255,0.15);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 7;" +
                        "-fx-border-color: rgba(255,255,255,0.4);" +
                        "-fx-border-radius: 7;" +
                        "-fx-padding: 8 18;" +
                        "-fx-cursor: hand;"
        );
        back.setOnAction(e -> {

            if (Session.get() == null) {
                return;
            }

            switch (Session.get().getRole()) {

                case CUSTOMER:
                    new CustomerDashboard().show(stage);
                    break;

                case DISPATCH_STAFF:
                    new DispatchDashboard().show(stage);
                    break;

                case MERCHANT:
                    new MerchantDashboard().show(stage);
                    break;

                case ADMIN:
                    new AdminDashboard().show(stage);
                    break;
            }
        });

        StackPane headerPane = new StackPane(header, back);
        StackPane.setAlignment(back, Pos.TOP_RIGHT);
        StackPane.setMargin(back, new Insets(22, 25, 0, 0));


        // Main form and price summary
        VBox form = buildForm();
        VBox preview = buildPreview();

        HBox center = new HBox(18, form, preview);
        center.setAlignment(Pos.TOP_LEFT);

        HBox.setHgrow(form, Priority.ALWAYS);
        form.setMaxWidth(Double.MAX_VALUE);

        // Shipment Management Section
        Label tableTitle = new Label("Shipment Management");
        tableTitle.setStyle(
                "-fx-font-size: 19px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #172D50;"
        );

        Label tableSubtitle = new Label(
                "Select one shipment to generate a label or duplicate it. " +
                        "Select multiple shipments to consolidate them."
        );
        tableSubtitle.setWrapText(true);
        tableSubtitle.setStyle(
                "-fx-font-size: 12px;" +
                        "-fx-text-fill: #718096;"
        );

// Management buttons
        HBox managementButtons = new HBox(
                10,
                labelBtn,
                duplicateBtn,
                consolidateBtn
        );
        managementButtons.setAlignment(Pos.CENTER_LEFT);

// Table section
        VBox tableSection = new VBox(
                12,
                tableTitle,
                tableSubtitle,
                managementButtons,
                buildTable()
        );



        // Page content
        VBox content = new VBox(18, center, tableSection);
        content.setPadding(new Insets(20));

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle(
                "-fx-background: #F4F7FB;" +
                        "-fx-background-color: #F4F7FB;"
        );

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(18));
        root.setTop(headerPane);
        root.setCenter(scrollPane);
        root.setStyle("-fx-background-color: #F4F7FB;");

        if (currentUser != null) {
            senderField.setText(currentUser.getFullName());
        }

        stage.setTitle(
                "Parcel Shipping" +
                        (currentUser != null ? " - " + currentUser.getFullName() : "")
        );

        stage.setMinWidth(950);
        stage.setMinHeight(700);
        stage.setScene(new Scene(root, 1100, 800));

        // Display shipments that were saved during previous sessions.
        loadShipments();

        stage.show();
        updatePreview();
    }}