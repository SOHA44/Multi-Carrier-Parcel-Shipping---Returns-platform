package GUI;

import Shipping.Couriers_Factory.Courier;
import Shipping.Couriers_Factory.Courier_Factory;

import Shipping.Strategy_pattern.Economy_Shipping;
import Shipping.Strategy_pattern.Express_Shipping;
import Shipping.Decorator_pattern.Fragile_Service;
import Shipping.Decorator_pattern.Insurance_Service;
import Shipping.Strategy_pattern.Shipping_Context;
import Shipping.Decorator_pattern.Shipping_Services;
import Shipping.Strategy_pattern.Shipping_Strategy;
import Shipping.Strategy_pattern.Standard_Shipping;
import Shipping.Decorator_pattern.basic_shipping;
import Shipping.shipment;
import Shipping.Builder_pattern.shipment_builder_implementation;
import Shipping.Builder_pattern.shipment_director;
import Shipping.shipment_dao;
import Shipping.ConsolidatedShipment;

import Users.Session;
import Users.User;
import Addresses.Address;
import Addresses.AddressDAO;
import javafx.util.StringConverter;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.Separator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;


public class ShippingApp extends Application {

    private void loadSenderAddresses() {
        if (currentUser == null) return;

        List<Address> addresses = addressDAO.getAddressesByUserId(currentUser.getId());

        senderAddressBox.getItems().setAll(addresses);

        if (!addresses.isEmpty()) {
            senderAddressBox.setValue(addresses.get(0));
        }
    }
    private void setupSenderAddressBox() {

        senderAddressBox.setMaxWidth(Double.MAX_VALUE);

        senderAddressBox.setConverter(new StringConverter<>() {

            @Override
            public String toString(Address address) {
                if (address == null) {
                    return "";
                }

                return address.getLabel() + " — " + address.getFullAddress();
            }

            @Override
            public Address fromString(String string) {
                return null;
            }
        });
    }
    private static final String CURRENCY = "EGP";

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");


    private final shipment_dao shipmentDao = new shipment_dao();


    private final Map<String, Shipping_Strategy> strategies =
            new LinkedHashMap<>();


    private final ObservableList<Row> rows =
            FXCollections.observableArrayList();

    private final ObservableList<shipment> shipments =
            FXCollections.observableArrayList();

    private final ObservableList<ConsolidatedShipment> consolidatedShipments =
            FXCollections.observableArrayList();



    private TableView<Row> shipmentTable;

    // form fields

    private final TextField senderField = new TextField();
    private final TextField receiverField = new TextField();
    private final TextField customerEmailField = new TextField();

    private final ComboBox<Address> senderAddressBox = new ComboBox<>();
    private final AddressDAO addressDAO = new AddressDAO();

    private final TextField descField = new TextField();

    private final TextField weightField = new TextField();
    private final TextField distanceField = new TextField();



    private final ComboBox<String> typeBox = new ComboBox<>();
    private final ComboBox<String> courierBox = new ComboBox<>();



    private final CheckBox fragileBox =
            new CheckBox("Fragile handling (+15)");

    private final CheckBox insuranceBox =
            new CheckBox("Insurance (+20)");



    private final Label serviceLabel = new Label("-");
    private final Label daysLabel = new Label("-");
    private final Label priceLabel = new Label("-");

    private final Label errorLabel = new Label();



    private final Button createBtn = new Button("Create Shipment");
    private final Button clearBtn = new Button("Clear");

    private final Button labelBtn = new Button("Generate Label");
    private final Button duplicateBtn = new Button("Duplicate");
    private final Button consolidateBtn = new Button("Consolidate");



    private User currentUser;



    private record Row(
            int id,
            String sender,
            String receiver,
            String courier,
            String service,
            String cost,
            String days,
            String deliveryDate
    ) {}

    private record Quote(
            Shipping_Services services,
            int days
    ) {}


    @Override
    public void start(Stage stage) {
        showShippingScreen(stage);
    }


    private VBox buildForm() {

        Label title = new Label("Create New Shipment");

        title.setStyle(
                "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #172D50;"
        );

        Label subtitle = new Label(
                "Enter sender, receiver and parcel information"
        );

        subtitle.setStyle(
                "-fx-font-size: 12px;" +
                        "-fx-text-fill: #718096;"
        );

        Label senderSection = new Label("SENDER & RECEIVER DETAILS");

        senderSection.setStyle(
                "-fx-font-size: 11px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #3973B9;"
        );

        Label parcelSection = new Label("PARCEL DETAILS");

        parcelSection.setStyle(
                "-fx-font-size: 11px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #3973B9;"
        );


        // GridPane layout

        GridPane grid = new GridPane();

        grid.setHgap(14);
        grid.setVgap(13);

        ColumnConstraints labels = new ColumnConstraints();
        labels.setMinWidth(125);

        ColumnConstraints fields = new ColumnConstraints();
        fields.setHgrow(Priority.ALWAYS);

        grid.getColumnConstraints().addAll(labels, fields);


        int row = 0;

        // Sender and receiver

        grid.add(senderSection, 0, row++, 2, 1);

        grid.addRow(
                row++,
                new Label("Sender name"),
                senderField
        );

        grid.addRow(row++, new Label("Sender address"), senderAddressBox);

        grid.addRow(
                row++,
                new Label("Receiver name"),
                receiverField
        );

        grid.addRow(
                row++,
                new Label("Receiver Email"),
                customerEmailField
        );



        grid.add(new Separator(), 0, row++, 2, 1);


        // Parcel details

        grid.add(parcelSection, 0, row++, 2, 1);

        grid.addRow(
                row++,
                new Label("Description"),
                descField
        );

        grid.addRow(
                row++,
                new Label("Weight (kg)"),
                weightField
        );

        grid.addRow(
                row++,
                new Label("Distance (km)"),
                distanceField
        );

        grid.addRow(
                row++,
                new Label("Shipping type"),
                typeBox
        );

        grid.addRow(
                row++,
                new Label("Courier"),
                courierBox
        );


        // Additional services

        fragileBox.setStyle("-fx-text-fill: #34445C;");
        insuranceBox.setStyle("-fx-text-fill: #34445C;");

        VBox options = new VBox(
                10,
                fragileBox,
                insuranceBox
        );

        grid.add(options, 1, row++);


        // Style form controls

        Control[] controls = {
                senderField,
                senderAddressBox,
                receiverField,
                customerEmailField,
                descField,
                weightField,
                distanceField,
                typeBox,
                courierBox
        };

        for (Control control : controls) {
            styleInput(control);
        }


        // Error message

        errorLabel.setStyle(
                "-fx-text-fill: #D32F2F;" +
                        "-fx-font-size: 12px;"
        );

        errorLabel.setWrapText(true);


        // Create button

        createBtn.setDefaultButton(true);
        createBtn.setOnAction(e -> reviewShipment());

        createBtn.setStyle(
                "-fx-background-color: #2463B5;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 7;" +
                        "-fx-padding: 10 18;"
        );


        // Clear button

        clearBtn.setOnAction(e -> clearForm());

        clearBtn.setStyle(
                "-fx-background-color: #E9EEF5;" +
                        "-fx-text-fill: #34445C;" +
                        "-fx-background-radius: 7;" +
                        "-fx-padding: 10 18;"
        );


        // Other buttons

        labelBtn.setOnAction(e -> generateShippingLabel());
        duplicateBtn.setOnAction(e -> duplicateShipment());
        consolidateBtn.setOnAction(e -> consolidateParcels());


        // Form buttons

        HBox buttons = new HBox(
                10,
                createBtn,
                clearBtn
        );


        // Main form container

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


    private void styleInput(Control control) {

        control.setStyle(
                "-fx-background-color: #F7F9FC;" +
                        "-fx-border-color: #DCE4EF;" +
                        "-fx-border-radius: 7;" +
                        "-fx-background-radius: 7;" +
                        "-fx-padding: 9;" +
                        "-fx-font-size: 13px;"
        );
    }


    private VBox buildPreview() {

        Label head = new Label("Price Summary");

        head.setStyle(
                "-fx-font-size: 19px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #172D50;"
        );


        Label description = new Label("Your shipment estimate");

        description.setStyle(
                "-fx-text-fill: #718096;" +
                        "-fx-font-size: 12px;"
        );


        Label serviceTitle = new Label("SELECTED SERVICE");

        serviceTitle.setStyle(
                "-fx-text-fill: #718096;" +
                        "-fx-font-size: 10px;" +
                        "-fx-font-weight: bold;"
        );

        serviceLabel.setWrapText(true);

        serviceLabel.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-text-fill: #26364D;" +
                        "-fx-font-weight: bold;"
        );


        Label deliveryTitle = new Label("ESTIMATED DELIVERY");

        deliveryTitle.setStyle(
                "-fx-text-fill: #718096;" +
                        "-fx-font-size: 10px;" +
                        "-fx-font-weight: bold;"
        );

        daysLabel.setStyle(
                "-fx-font-size: 15px;" +
                        "-fx-text-fill: #26364D;"
        );


        Label costTitle = new Label("TOTAL COST");

        costTitle.setStyle(
                "-fx-text-fill: #718096;" +
                        "-fx-font-size: 10px;" +
                        "-fx-font-weight: bold;"
        );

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



    //  STRATEGY + DECORATOR PATTERNS

    private Quote quote(double weight, double distance) {

        Shipping_Strategy strategy =
                strategies.get(typeBox.getValue());
        Courier_Factory courierFactory = new Courier_Factory();

        Courier courier = courierFactory.create_courier(courierBox.getValue());
        Shipping_Services service =
                new basic_shipping(strategy, weight, distance,courier);


        // Decorator Pattern

        if (fragileBox.isSelected()) {
            service = new Fragile_Service(service);
        }

        if (insuranceBox.isSelected()) {
            service = new Insurance_Service(service);
        }


        int days = new Shipping_Context(strategy)
                .get_delivery_days();

        return new Quote(service, days);
    }



    //  UPDATE PRICE PREVIEW

    private void updatePreview() {

        try {

            double weight = parse(weightField);
            double distance = parse(distanceField);

            if (weight <= 0 || distance <= 0) {
                throw new NumberFormatException();
            }

            Quote quote = quote(weight, distance);

            serviceLabel.setText(
                    quote.services().get_description()
            );

            daysLabel.setText(
                    quote.days() +
                            (quote.days() == 1 ? " day" : " days")
            );

            priceLabel.setText(
                    money(quote.services().get_cost())
            );

        } catch (NumberFormatException ex) {

            serviceLabel.setText("-");
            daysLabel.setText("-");
            priceLabel.setText("-");
        }
    }
    //  BUILD SHIPMENT TABLE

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


        shipmentTable.getColumns().add(
                col("ID", r -> String.valueOf(r.id()), 60)
        );

        shipmentTable.getColumns().add(
                col("Sender", Row::sender, 120)
        );

        shipmentTable.getColumns().add(
                col("Receiver", Row::receiver, 120)
        );

        shipmentTable.getColumns().add(
                col("Courier", Row::courier, 100)
        );

        shipmentTable.getColumns().add(
                col("Service", Row::service, 200)
        );

        shipmentTable.getColumns().add(
                col("Days", Row::days, 80)
        );

        shipmentTable.getColumns().add(
                col("Delivery Date", Row::deliveryDate, 120)
        );

        shipmentTable.getColumns().add(
                col("Cost", Row::cost, 110)
        );


        shipmentTable.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: #E1E8F0;" +
                        "-fx-border-radius: 10;"
        );

        return shipmentTable;
    }


    private TableColumn<Row, String> col(
            String title,
            Function<Row, String> getter,
            double width
    ) {

        TableColumn<Row, String> column =
                new TableColumn<>(title);

        column.setCellValueFactory(
                data -> new SimpleStringProperty(
                        getter.apply(data.getValue())
                )
        );

        column.setPrefWidth(width);

        return column;
    }



    //  REVIEW SHIPMENT

    private void reviewShipment() {

        errorLabel.setText("");

        try {

            // Validate weight and distance

            double weight = parse(weightField);
            double distance = parse(distanceField);

            if (weight <= 0 || distance <= 0) {

                errorLabel.setText(
                        "Weight and distance must be greater than zero."
                );

                return;
            }


            // Validate receiver email

            String customerEmail =
                    customerEmailField.getText().trim();

            if (customerEmail.isEmpty()) {

                errorLabel.setText(
                        "Please enter the customer's email."
                );

                return;
            }


            // Retrieve customer ID using email

            int customerId =
                    shipmentDao.getCustomerIdByEmail(customerEmail);

            if (customerId == -1) {

                errorLabel.setText(
                        "No customer found with this email."
                );

                return;
            }


            // Builder Pattern

            shipment_director director =
                    new shipment_director();

            director.setshipment(
                    new shipment_builder_implementation()
            );

            Address selectedAddress = senderAddressBox.getValue();

            if (selectedAddress == null) {
                errorLabel.setText("Please select a sender address.");
                return;
            }

            director.construct_shipment(
                    senderField.getText(),
                    receiverField.getText(),
                    selectedAddress.getFullAddress(),
                    weight,
                    distance,
                    descField.getText()
            );


            shipment s = director.getshipment();


            // Assign customer information

            s.setcustmoer_id(customerId);
            s.setcustomer_email(customerEmail);


            // Calculate price and delivery days

            Quote quote = quote(weight, distance);

            int days = quote.days();

            LocalDate deliveryDate =
                    LocalDate.now().plusDays(days);


            // Factory Pattern

            Courier courier = new Courier_Factory()
                    .create_courier(courierBox.getValue());

            if (courier == null) {

                errorLabel.setText(
                        "Please select a valid courier."
                );

                return;
            }


            // Set shipment information

            s.setDeliveryDays(days);
            s.setDeliveryDate(deliveryDate);
            s.setStatus("Pending");

            s.setCourier(courier);

            s.setCost(
                    (float) quote.services().get_cost()
            );

            s.setShippingType(typeBox.getValue());

            s.setFragile(fragileBox.isSelected());
            s.setInsurance(insuranceBox.isSelected());

            s.setServiceDescription(
                    quote.services().get_description()
            );


            // Build confirmation summary

            String summary = buildShipmentSummary(
                    s,
                    courier,
                    quote,
                    days,
                    deliveryDate,
                    customerEmail
            );


            // Confirmation dialog

            Alert confirmation =
                    new Alert(Alert.AlertType.CONFIRMATION);

            confirmation.setTitle("Shipment Summary");

            confirmation.setHeaderText(
                    "Review your shipment before confirming"
            );

            confirmation.setContentText(summary);


            Optional<ButtonType> result =
                    confirmation.showAndWait();


            // Save if confirmed

            if (result.isPresent() &&
                    result.get() == ButtonType.OK) {

                saveShipment(
                        s,
                        courier,
                        quote,
                        days,
                        deliveryDate
                );
            }

        } catch (NumberFormatException ex) {

            errorLabel.setText(
                    "Weight and distance must be valid numbers."
            );

        } catch (IllegalArgumentException ex) {

            errorLabel.setText(ex.getMessage());
        }
    }


    //  BUILD SHIPMENT SUMMARY


    private String buildShipmentSummary(
            shipment s,
            Courier courier,
            Quote quote,
            int days,
            LocalDate deliveryDate,
            String customerEmail
    ) {

        return "SHIPMENT SUMMARY\n\n" +

                "Shipment ID: Assigned automatically after confirmation\n\n" +

                "SENDER DETAILS\n" +
                "Sender: " + s.getSenderName() + "\n" +
                "Address: " + s.getDeliveryAddress() + "\n\n" +

                "RECEIVER DETAILS\n" +
                "Receiver: " + s.getRecieverName() + "\n" +
                "Email: " + customerEmail + "\n\n" +

                "PARCEL DETAILS\n" +
                "Description: " + s.getDescription() + "\n" +
                "Weight: " + s.getWeight() + " kg\n" +
                "Distance: " + s.getDistance() + " km\n\n" +

                "SHIPPING DETAILS\n" +
                "Courier: " + courier.get_courier_name() + "\n" +
                "Service: " +
                quote.services().get_description() + "\n" +
                "Delivery Days: " + days + "\n" +

                "Estimated Delivery: " +
                deliveryDate.format(DATE_FORMAT) + "\n\n" +

                "TOTAL COST: " +
                money(quote.services().get_cost());
    }


    //  SAVE SHIPMENT

    private void saveShipment(
            shipment s,
            Courier courier,
            Quote quote,
            int days,
            LocalDate deliveryDate
    ) {

        boolean saved = shipmentDao.addShipment(s);

        if (!saved) {

            errorLabel.setText(
                    "Failed to save shipment in the database."
            );

            return;
        }

        // Send parcel

        courier.shipparcel();

        // Add shipment to application data
        shipments.add(s);


        // Add shipment to table
        rows.add(new Row(
                s.getId(),
                s.getSenderName(),
                s.getRecieverName(),
                courier.get_courier_name(),
                quote.services().get_description(),
                money(quote.services().get_cost()),
                days + " days",
                deliveryDate.format(DATE_FORMAT)
        ));


        // Success message

        Alert success =
                new Alert(Alert.AlertType.INFORMATION);

        success.setTitle("Shipment Created");

        success.setHeaderText(
                "Shipment created successfully!"
        );

        success.setContentText(
                "Shipment ID: " + s.getId() +
                        "\nDelivery Days: " + s.getDeliveryDays()
        );

        success.showAndWait();


        clearForm();
    }


    //LOAD SHIPMENTS FROM DATABASE

    // LOAD SHIPMENTS FROM DATABASE

    private void loadShipments() {

        shipments.clear();
        rows.clear();

        if (currentUser == null) {
            errorLabel.setText("Please log in first.");
            return;
        }

        List<shipment> savedShipments =
                shipmentDao.getAllShipments_forspecific_marchent(
                        currentUser.getId()
                );

        for (shipment s : savedShipments) {

            shipments.add(s);

            String deliveryDate =
                    s.getDeliveryDate() == null
                            ? "-"
                            : s.getDeliveryDate().format(DATE_FORMAT);

            String courierName =
                    s.getCourier() == null
                            ? "-"
                            : s.getCourier().get_courier_name();

            String service =
                    s.getServiceDescription() == null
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



    //  GENERATE SHIPPING LABEL

    private void generateShippingLabel() {

        Row selectedRow =
                shipmentTable.getSelectionModel()
                        .getSelectedItem();


        if (selectedRow == null) {

            new Alert(
                    Alert.AlertType.WARNING,
                    "Please select a shipment first."
            ).showAndWait();

            return;
        }


        // Find original shipment

        shipment selectedShipment = shipments.stream()
                .filter(s -> s.getId() == selectedRow.id())
                .findFirst()
                .orElse(null);


        if (selectedShipment == null) {
            return;
        }


        // Generate tracking number

        String trackingNumber = String.format(
                "TRK-%06d",
                selectedShipment.getId()
        );


        // Create label window

        Stage labelStage = new Stage();

        labelStage.setTitle(
                "Shipping Label - " + trackingNumber
        );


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
                "SENDER\n" +
                        selectedShipment.getSenderName() +
                        "\n" +
                        selectedShipment.getDeliveryAddress()
        );


        Label receiver = new Label(
                "RECEIVER\n" +
                        selectedShipment.getRecieverName()
        );

        Label parcel = new Label(
                "PARCEL DETAILS\n" +
                        "Description: " +
                        selectedShipment.getDescription() +
                        "\nWeight: " +
                        selectedShipment.getWeight() + " kg" +
                        "\nDistance: " +
                        selectedShipment.getDistance() + " km"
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


    // =====================================================
    // 11. DUPLICATE SHIPMENT
    // =====================================================

    private void duplicateShipment() {

        Row selectedRow =
                shipmentTable.getSelectionModel()
                        .getSelectedItem();


        if (selectedRow == null) {

            new Alert(
                    Alert.AlertType.WARNING,
                    "Please select a shipment to duplicate."
            ).showAndWait();

            return;
        }


        // Find original shipment

        shipment original = shipments.stream()
                .filter(s -> s.getId() == selectedRow.id())
                .findFirst()
                .orElse(null);


        if (original == null) {
            return;
        }


        // Prototype Pattern

        shipment copy = original.copy();

        copy.setId(0);
        copy.setTrackingNumber(null);


        // Fill form with copied information

        senderField.setText(copy.getSenderName());

        receiverField.setText(copy.getRecieverName());

        customerEmailField.setText(
                original.getCustomer_email()
        );

        senderAddressBox.getItems().stream()
                .filter(address -> address.getFullAddress()
                        .equals(copy.getDeliveryAddress()))
                .findFirst()
                .ifPresent(senderAddressBox::setValue);

        descField.setText(
                copy.getDescription()
        );

        weightField.setText(
                String.valueOf(copy.getWeight())
        );

        distanceField.setText(
                String.valueOf(copy.getDistance())
        );


        // Restore courier

        courierBox.setValue(
                copy.getCourier() == null
                        ? null
                        : copy.getCourier().get_courier_name()
        );


        // Restore shipping type

        typeBox.setValue(
                copy.getShippingType() == null
                        ? "Standard"
                        : copy.getShippingType()
        );


        // Restore additional services

        fragileBox.setSelected(copy.isFragile());

        insuranceBox.setSelected(copy.isInsurance());


        updatePreview();


        new Alert(
                Alert.AlertType.INFORMATION,
                "Shipment copied successfully. You can edit it before creating a new shipment."
        ).showAndWait();
    }


    // =====================================================
    // 12. CONSOLIDATE SHIPMENTS
    // =====================================================

    private void consolidateParcels() {

        // Get selected rows

        List<Row> selectedRows = new ArrayList<>(
                shipmentTable.getSelectionModel()
                        .getSelectedItems()
        );


        if (selectedRows.size() < 2) {

            new Alert(
                    Alert.AlertType.WARNING,
                    "Please select at least two shipments."
            ).showAndWait();

            return;
        }


        // Find original shipment objects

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


        // Validate shipment information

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


            if (!sameSender ||
                    !sameReceiver ||
                    !sameAddress ||
                    !sameCourier) {

                new Alert(
                        Alert.AlertType.WARNING,
                        "Selected shipments must have the same sender, receiver, sender address and courier."
                ).showAndWait();

                return;
            }
        }


        // Create consolidated shipment

        int consolidationId =
                consolidatedShipments.size() + 1;


        ConsolidatedShipment consolidated =
                new ConsolidatedShipment(
                        consolidationId,
                        selectedParcels
                );


        consolidatedShipments.add(consolidated);


        // Calculate total weight

        double totalWeight =
                consolidated.getTotalWeight();


        // Build summary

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


        summary.append("Sender Address: ")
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


        // Show result

        Alert result =
                new Alert(Alert.AlertType.INFORMATION);

        result.setTitle("Parcels Consolidated");

        result.setHeaderText(
                "Consolidation completed successfully!"
        );

        result.setContentText(summary.toString());

        result.showAndWait();


        shipmentTable.getSelectionModel()
                .clearSelection();
    }

    // CLEAR FORM

    private void clearForm() {

        senderField.clear();
        receiverField.clear();
        customerEmailField.clear();

        senderAddressBox.getSelectionModel().clearSelection();
        descField.clear();

        weightField.clear();
        distanceField.clear();


        typeBox.setValue("Standard");
        courierBox.setValue("DHL");


        fragileBox.setSelected(false);
        insuranceBox.setSelected(false);


        errorLabel.setText("");

        serviceLabel.setText("-");
        daysLabel.setText("-");
        priceLabel.setText("-");
    }


    // =====================================================
    //  HELPER METHODS


    private static double parse(TextField field) {

        return Double.parseDouble(
                field.getText().trim().replace(',', '.')
        );
    }


    private static String money(double value) {

        return String.format(
                "%.2f %s",
                value,
                CURRENCY
        );
    }



    //  SHOW SHIPPING SCREEN

    public void showShippingScreen(Stage stage) {

        currentUser = Session.get();


        // Initialize strategies

        strategies.put(
                "Economy",
                new Economy_Shipping()
        );

        strategies.put(
                "Standard",
                new Standard_Shipping()
        );

        strategies.put(
                "Express",
                new Express_Shipping()
        );


        // Shipping type options

        typeBox.getItems().setAll(
                strategies.keySet()
        );

        typeBox.setValue("Standard");


        // Courier options

        courierBox.getItems().setAll(
                "DHL",
                "Aramex",
                "Bosta",
                "FedEx"
        );

        courierBox.setValue("DHL");


        typeBox.setMaxWidth(Double.MAX_VALUE);
        courierBox.setMaxWidth(Double.MAX_VALUE);


        // Form placeholders

        senderField.setPromptText("Enter sender name");

        receiverField.setPromptText("Enter receiver name");

        customerEmailField.setPromptText(
                "Enter receiver's registered email"
        );

        senderAddressBox.setPromptText("Select sender address");

        setupSenderAddressBox();
        loadSenderAddresses();

        descField.setPromptText(
                "Describe the parcel contents"
        );

        weightField.setPromptText("Enter weight in kg");

        distanceField.setPromptText("Enter distance in km");


        // Preview listeners

        weightField.textProperty().addListener(
                (o, oldValue, newValue) -> updatePreview()
        );

        distanceField.textProperty().addListener(
                (o, oldValue, newValue) -> updatePreview()
        );

        typeBox.valueProperty().addListener(
                (o, oldValue, newValue) -> updatePreview()
        );

        fragileBox.selectedProperty().addListener(
                (o, oldValue, newValue) -> updatePreview()
        );

        insuranceBox.selectedProperty().addListener(
                (o, oldValue, newValue) -> updatePreview()
        );
        courierBox.valueProperty().addListener(
                (o, oldValue, newValue) -> updatePreview()
        );

        // =================================
        // HEADER
        // =================================

        Label title = new Label(
                "Multi-Carrier Parcel Shipping"
        );

        title.setStyle(
                "-fx-font-size: 25px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: white;"
        );


        Label subtitle = new Label(
                "Create, manage and track your shipments in one place"
        );

        subtitle.setStyle(
                "-fx-font-size: 13px;" +
                        "-fx-text-fill: #D6E2F4;"
        );


        VBox header = new VBox(
                7,
                title,
                subtitle
        );

        header.setPadding(
                new Insets(22, 25, 22, 25)
        );

        header.setStyle(
                "-fx-background-color: #172D50;" +
                        "-fx-background-radius: 12;"
        );


        // Back button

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


        // Header layout

        StackPane headerPane =
                new StackPane(header, back);

        StackPane.setAlignment(
                back,
                Pos.TOP_RIGHT
        );

        StackPane.setMargin(
                back,
                new Insets(22, 25, 0, 0)
        );


        // =================================
        // MAIN FORM AND PREVIEW
        // =================================

        VBox form = buildForm();

        VBox preview = buildPreview();


        HBox center = new HBox(
                18,
                form,
                preview
        );

        center.setAlignment(Pos.TOP_LEFT);

        HBox.setHgrow(
                form,
                Priority.ALWAYS
        );

        form.setMaxWidth(Double.MAX_VALUE);


        // SHIPMENT MANAGEMENT SECTION


        Label tableTitle = new Label(
                "Shipment Management"
        );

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

        managementButtons.setAlignment(
                Pos.CENTER_LEFT
        );


        // Table section

        VBox tableSection = new VBox(
                12,
                tableTitle,
                tableSubtitle,
                managementButtons,
                buildTable()
        );

        // PAGE CONTENT


        VBox content = new VBox(
                18,
                center,
                tableSection
        );

        content.setPadding(
                new Insets(20)
        );


        // ScrollPane

        ScrollPane scrollPane =
                new ScrollPane(content);

        scrollPane.setFitToWidth(true);

        scrollPane.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        scrollPane.setStyle(
                "-fx-background: #F4F7FB;" +
                        "-fx-background-color: #F4F7FB;"
        );


        // ROOT LAYOUT


        BorderPane root = new BorderPane();

        root.setPadding(
                new Insets(18)
        );

        root.setTop(headerPane);
        root.setCenter(scrollPane);

        root.setStyle(
                "-fx-background-color: #F4F7FB;"
        );


        // Set current user's name

        if (currentUser != null) {

            senderField.setText(
                    currentUser.getFullName()
            );
        }


        // Stage settings

        stage.setTitle(
                "Parcel Shipping" +
                        (currentUser != null
                                ? " - " + currentUser.getFullName()
                                : "")
        );

        stage.setMinWidth(950);
        stage.setMinHeight(700);

        stage.setScene(
                new Scene(root, 1100, 800)
        );


        // Load saved shipments

        loadShipments();


        stage.show();

        updatePreview();
    }

}
