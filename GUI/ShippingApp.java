package GUI;

import Addresses.Address;
import Addresses.AddressDAO;
import GUI.UIHelper;
import Shipping.ConsolidatedShipment;
import Shipping.Builder_pattern.shipment_builder_implementation;
import Shipping.Builder_pattern.shipment_director;
import Shipping.Couriers_Factory.Courier;
import Shipping.Couriers_Factory.Courier_Factory;
import Shipping.Decorator_pattern.Fragile_Service;
import Shipping.Decorator_pattern.Insurance_Service;
import Shipping.Decorator_pattern.Shipping_Services;
import Shipping.Decorator_pattern.basic_shipping;
import Shipping.Strategy_pattern.Economy_Shipping;
import Shipping.Strategy_pattern.Express_Shipping;
import Shipping.Strategy_pattern.Shipping_Context;
import Shipping.Strategy_pattern.Shipping_Strategy;
import Shipping.Strategy_pattern.Standard_Shipping;
import Shipping.shipment;
import Shipping.shipment_dao;
import Users.Session;
import Users.User;
import Users.UserRole;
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
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

public class ShippingApp extends javafx.application.Application {

    private static final String CURRENCY = "EGP";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final shipment_dao shipmentDao = new shipment_dao();
    private final AddressDAO addressDAO = new AddressDAO();

    private final Map<String, Shipping_Strategy> strategies = new LinkedHashMap<>();
    private final ObservableList<Row> rows = FXCollections.observableArrayList();
    private final ObservableList<shipment> shipments = FXCollections.observableArrayList();
    private final ObservableList<ConsolidatedShipment> consolidatedShipments = FXCollections.observableArrayList();

    private final TableView<Row> shipmentTable = new TableView<>();

    private TextField senderField;
    private TextField receiverField;
    private TextField customerEmailField;
    private ComboBox<Address> senderAddressBox;
    private TextField descField;
    private TextField weightField;
    private TextField distanceField;
    private ComboBox<String> typeBox;
    private ComboBox<String> courierBox;
    private CheckBox fragileCheck;
    private CheckBox insuranceCheck;

    private Label serviceLabel;
    private Label daysLabel;
    private Label priceLabel;
    private Label errorLabel;

    private Button createBtn;
    private Button clearBtn;
    private Button labelBtn;
    private Button duplicateBtn;
    private Button consolidateBtn;

    private User currentUser;

    private record Row(int id, String sender, String receiver, String courier,
                       String service, String cost, String days, String deliveryDate) {
    }

    private record Quote(Shipping_Services services, int days, Courier courier) {
    }

    @Override
    public void start(Stage stage) {
        showShippingScreen(stage);
    }

    private void showShippingScreen(Stage stage) {
        currentUser = Session.get();

        strategies.clear();
        strategies.put("Economy", new Economy_Shipping());
        strategies.put("Standard", new Standard_Shipping());
        strategies.put("Express", new Express_Shipping());

        VBox form = buildForm();
        VBox preview = buildPreview();
        buildTable();

        setupSenderAddressBox();
        loadSenderAddresses();
        addPreviewListeners();

        Label pageTitle = new Label("Multi-Carrier Parcel Shipping");
        pageTitle.setStyle("-fx-font-size: 25px; -fx-font-weight: bold; -fx-text-fill: #263B55;");

        Label subtitle = new Label("Create, manage and track your shipments in one place");
        subtitle.setStyle("-fx-font-size: 13px; -fx-text-fill: #667085;");

        VBox titleBox = new VBox(5, pageTitle, subtitle);
        titleBox.setPadding(new Insets(5, 0, 12, 0));

        Button backButton = UIHelper.createSecondaryButton("Back");
        backButton.setOnAction(e -> goBack(stage));

        StackPane header = new StackPane(titleBox, backButton);
        StackPane.setAlignment(titleBox, Pos.CENTER_LEFT);
        StackPane.setAlignment(backButton, Pos.TOP_RIGHT);
        StackPane.setMargin(backButton, new Insets(3, 0, 0, 0));

        HBox topSections = new HBox(16, form, preview);
        HBox.setHgrow(form, Priority.ALWAYS);
        form.setMaxWidth(Double.MAX_VALUE);
        preview.setPrefWidth(270);
        preview.setMinWidth(245);

        Label managementTitle = UIHelper.createTitle("Shipment Management");
        Label managementSubtitle = UIHelper.createLabel(
                "Select a shipment to generate its label, duplicate it, or consolidate parcels."
        );
        managementSubtitle.setWrapText(true);

        labelBtn = UIHelper.createButton("Generate Label");
        duplicateBtn = UIHelper.createSecondaryButton("Duplicate Shipment");
        consolidateBtn = UIHelper.createSecondaryButton("Consolidate Parcels");

        labelBtn.setOnAction(e -> generateShippingLabel());
        duplicateBtn.setOnAction(e -> duplicateShipment());
        consolidateBtn.setOnAction(e -> consolidateParcels());

        HBox managementButtons = new HBox(10, labelBtn, duplicateBtn, consolidateBtn);
        managementButtons.setAlignment(Pos.CENTER_LEFT);

        VBox management = new VBox(10,
                managementTitle,
                managementSubtitle,
                managementButtons,
                shipmentTable
        );
        VBox.setVgrow(shipmentTable, Priority.ALWAYS);

        VBox content = new VBox(20, header, topSections, management);
        content.setPadding(new Insets(20));

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background: #F4F7FC; -fx-background-color: #F4F7FC;");

        BorderPane root = new BorderPane(scrollPane);
        root.setStyle("-fx-background-color: #F4F7FC;");

        if (currentUser != null) {
            senderField.setText(currentUser.getFullName());
        }

        String userName = currentUser == null ? "" : " - " + currentUser.getFullName();
        stage.setTitle("Parcel Shipping" + userName);
        stage.setMinWidth(950);
        stage.setMinHeight(700);
        stage.setScene(new Scene(root, 1100, 800));

        loadShipments();
        updatePreview();
        stage.show();
    }

    private void goBack(Stage stage) {
        User user = Session.get();
        if (user == null) {
            showAlert(Alert.AlertType.WARNING, "Session", "No logged-in user was found.");
            return;
        }

        UserRole role = user.getRole();
        if (role == null) {
            showAlert(Alert.AlertType.WARNING, "Navigation", "Your account role is not available.");
            return;
        }

        switch (role) {
            case CUSTOMER -> new CustomerDashboard().show(stage);
            case DISPATCH_STAFF -> new DispatchDashboard().show(stage);
            case MERCHANT -> new MerchantDashboard().show(stage);
            case ADMIN -> new AdminDashboard().show(stage);
        }
    }

    // ==================== FORM UI ====================

    private VBox buildForm() {
        Label title = UIHelper.createTitle("Create Shipment");

        senderField = UIHelper.createTextField("Sender name");
        receiverField = UIHelper.createTextField("Receiver name");
        customerEmailField = UIHelper.createTextField("Customer email");
        senderAddressBox = UIHelper.createComboBox();
        descField = UIHelper.createTextField("Parcel description");
        weightField = UIHelper.createTextField("Weight in kg");
        distanceField = UIHelper.createTextField("Distance in km");

        typeBox = UIHelper.createComboBox();
        typeBox.getItems().setAll(strategies.keySet());
        typeBox.setValue("Standard");

        courierBox = UIHelper.createComboBox();
        courierBox.getItems().addAll("DHL", "Aramex", "Bosta", "FedEx");
        courierBox.setValue("DHL");

        fragileCheck = UIHelper.createCheckBox("Fragile parcel");
        insuranceCheck = UIHelper.createCheckBox("Add insurance");

        createBtn = UIHelper.createButton("Create Shipment");
        clearBtn = UIHelper.createSecondaryButton("Clear");
        createBtn.setOnAction(e -> reviewShipment());
        clearBtn.setOnAction(e -> clearForm());

        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(11);

        ColumnConstraints labelColumn = new ColumnConstraints();
        labelColumn.setPercentWidth(34);
        ColumnConstraints inputColumn = new ColumnConstraints();
        inputColumn.setPercentWidth(66);
        inputColumn.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(labelColumn, inputColumn);

        addFormRow(grid, "Sender", senderField, 0);
        addFormRow(grid, "Receiver", receiverField, 1);
        addFormRow(grid, "Sender address", senderAddressBox, 2);
        addFormRow(grid, "Customer email", customerEmailField, 3);
        addFormRow(grid, "Parcel description", descField, 4);
        addFormRow(grid, "Weight (kg)", weightField, 5);
        addFormRow(grid, "Distance (km)", distanceField, 6);
        addFormRow(grid, "Shipping type", typeBox, 7);
        addFormRow(grid, "Courier", courierBox, 8);

        HBox services = UIHelper.createHBox(18);
        services.getChildren().addAll(fragileCheck, insuranceCheck);

        HBox buttons = UIHelper.createHBox(10);
        buttons.getChildren().addAll(createBtn, clearBtn);

        errorLabel = UIHelper.createLabel("");
        errorLabel.setStyle("-fx-text-fill: #C0392B; -fx-font-size: 12px;");
        errorLabel.setWrapText(true);

        VBox form = UIHelper.createVBox(14);
        form.getChildren().addAll(title, grid, services, errorLabel, buttons);
        UIHelper.styleCard(form);
        return form;
    }

    private void addFormRow(GridPane grid, String label, Control control, int row) {
        grid.add(UIHelper.createLabel(label), 0, row);
        grid.add(control, 1, row);
        control.setMaxWidth(Double.MAX_VALUE);
    }

    private VBox buildPreview() {
        Label title = UIHelper.createTitle("Shipment Preview");
        serviceLabel = UIHelper.createLabel("-");
        daysLabel = UIHelper.createLabel("-");
        priceLabel = UIHelper.createTitle("-");

        VBox preview = UIHelper.createVBox(13);
        preview.getChildren().addAll(
                title,
                UIHelper.createLabel("Shipping service"),
                serviceLabel,
                new Separator(),
                UIHelper.createLabel("Estimated delivery"),
                daysLabel,
                new Separator(),
                UIHelper.createLabel("Total price"),
                priceLabel
        );
        UIHelper.styleCard(preview);
        return preview;
    }

    private void addPreviewListeners() {
        weightField.textProperty().addListener((obs, oldValue, newValue) -> updatePreview());
        distanceField.textProperty().addListener((obs, oldValue, newValue) -> updatePreview());
        typeBox.valueProperty().addListener((obs, oldValue, newValue) -> updatePreview());
        courierBox.valueProperty().addListener((obs, oldValue, newValue) -> updatePreview());
        fragileCheck.selectedProperty().addListener((obs, oldValue, newValue) -> updatePreview());
        insuranceCheck.selectedProperty().addListener((obs, oldValue, newValue) -> updatePreview());
    }

    private void setupSenderAddressBox() {
        senderAddressBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Address address) {
                if (address == null) return "";
                return address.getLabel() + " — " + address.getFullAddress();
            }

            @Override
            public Address fromString(String text) {
                return null;
            }
        });
    }

    private void loadSenderAddresses() {
        if (currentUser == null) return;

        List<Address> addresses = addressDAO.getAddressesByUserId(currentUser.getId());
        if (addresses == null) {
            addresses = new ArrayList<>();
        }

        senderAddressBox.setItems(FXCollections.observableArrayList(addresses));
        if (!addresses.isEmpty()) {
            senderAddressBox.getSelectionModel().selectFirst();
        }
    }

    // ==================== SHIPPING STRATEGY + DECORATOR ====================

    private Quote quote(double weight, double distance) {
        Shipping_Strategy strategy = strategies.get(typeBox.getValue());
        if (strategy == null) {
            throw new IllegalArgumentException("Please select a valid shipping type.");
        }

        Courier courier = new Courier_Factory().create_courier(courierBox.getValue());
        if (courier == null) {
            throw new IllegalArgumentException("Please select a valid courier.");
        }

        Shipping_Services service = new basic_shipping(strategy, weight, distance, courier);
        if (fragileCheck.isSelected()) {
            service = new Fragile_Service(service);
        }
        if (insuranceCheck.isSelected()) {
            service = new Insurance_Service(service);
        }

        int days = new Shipping_Context(strategy).get_delivery_days();
        return new Quote(service, days, courier);
    }

    private void updatePreview() {
        if (serviceLabel == null || daysLabel == null || priceLabel == null) return;

        try {
            if (weightField.getText().isBlank() || distanceField.getText().isBlank()) {
                resetPreview();
                return;
            }

            double weight = parse(weightField);
            double distance = parse(distanceField);
            if (weight <= 0 || distance <= 0) {
                resetPreview();
                return;
            }

            Quote currentQuote = quote(weight, distance);
            serviceLabel.setText(currentQuote.services().get_description());
            daysLabel.setText(currentQuote.days() + " day(s)");
            priceLabel.setText(money(currentQuote.services().get_cost()));
        } catch (RuntimeException ex) {
            resetPreview();
        }
    }

    private void resetPreview() {
        serviceLabel.setText("-");
        daysLabel.setText("-");
        priceLabel.setText("-");
    }

    // ==================== SHIPMENT TABLE ====================

    private void buildTable() {
        shipmentTable.setItems(rows);
        shipmentTable.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        shipmentTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        shipmentTable.setPlaceholder(new Label("No shipments available yet."));
        shipmentTable.setPrefHeight(300);
        shipmentTable.setStyle(
                "-fx-background-color: white; -fx-border-color: #E1E8F0; -fx-background-radius: 8;"
        );

        shipmentTable.getColumns().setAll(
                col("ID", Row::id, 55),
                col("Sender", Row::sender, 120),
                col("Receiver", Row::receiver, 120),
                col("Courier", Row::courier, 90),
                col("Service", Row::service, 130),
                col("Days", Row::days, 65),
                col("Delivery Date", Row::deliveryDate, 110),
                col("Cost", Row::cost, 90)
        );
    }

    private <T> TableColumn<Row, String> col(String title, Function<Row, T> getter, double width) {
        TableColumn<Row, String> column = new TableColumn<>(title);
        column.setCellValueFactory(data -> new SimpleStringProperty(
                Objects.toString(getter.apply(data.getValue()), "")
        ));
        column.setPrefWidth(width);
        return column;
    }

    // ==================== CREATE + SAVE SHIPMENT ====================

    private void reviewShipment() {
        errorLabel.setText("");

        try {
            if (currentUser == null) {
                throw new IllegalArgumentException("Please log in before creating a shipment.");
            }
            if (senderField.getText().isBlank() || receiverField.getText().isBlank()) {
                throw new IllegalArgumentException("Please enter sender and receiver names.");
            }
            if (customerEmailField.getText().isBlank()) {
                throw new IllegalArgumentException("Please enter the customer's email.");
            }

            Address selectedAddress = senderAddressBox.getValue();
            if (selectedAddress == null) {
                throw new IllegalArgumentException("Please select a sender address.");
            }
            if (descField.getText().isBlank()) {
                throw new IllegalArgumentException("Please enter the parcel description.");
            }

            double weight = parse(weightField);
            double distance = parse(distanceField);
            if (weight <= 0 || distance <= 0) {
                throw new IllegalArgumentException("Weight and distance must be greater than zero.");
            }

            String customerEmail = customerEmailField.getText().trim();
            int customerId = shipmentDao.getCustomerIdByEmail(customerEmail);
            if (customerId == -1) {
                throw new IllegalArgumentException("No customer was found with this email.");
            }

            shipment_director director = new shipment_director();
            director.setshipment(new shipment_builder_implementation());
            director.construct_shipment(
                    senderField.getText().trim(),
                    receiverField.getText().trim(),
                    selectedAddress.getFullAddress(),
                    weight,
                    distance,
                    descField.getText().trim()
            );

            shipment newShipment = director.getshipment();
            newShipment.setcustmoer_id(customerId);
            newShipment.setcustomer_email(customerEmail);

            Quote currentQuote = quote(weight, distance);
            double cost = currentQuote.services().get_cost();
            String serviceDescription = currentQuote.services().get_description();
            LocalDate deliveryDate = LocalDate.now().plusDays(currentQuote.days());

            // Store real model values using the shipment class setters.
            newShipment.setCourier(currentQuote.courier());
            newShipment.setCost((float) cost);
            newShipment.setDeliveryDays(currentQuote.days());
            newShipment.setDeliveryDate(deliveryDate);
            newShipment.setStatus("Pending");
            newShipment.setShippingType(typeBox.getValue());
            newShipment.setFragile(fragileCheck.isSelected());
            newShipment.setInsurance(insuranceCheck.isSelected());
            newShipment.setServiceDescription(serviceDescription);

            String summary = buildShipmentSummary(
                    selectedAddress.getFullAddress(), weight, distance,
                    currentQuote.courier().get_courier_name(), serviceDescription,
                    currentQuote.days(), deliveryDate, cost
            );

            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
            confirmation.setTitle("Confirm Shipment");
            confirmation.setHeaderText("Review shipment details");
            confirmation.setContentText(summary);
            confirmation.getButtonTypes().setAll(ButtonType.CANCEL, ButtonType.OK);

            confirmation.showAndWait().ifPresent(button -> {
                if (button == ButtonType.OK) {
                    saveShipment(newShipment, currentQuote);
                }
            });

        } catch (NumberFormatException ex) {
            errorLabel.setText("Please enter valid numeric values for weight and distance.");
        } catch (IllegalArgumentException ex) {
            errorLabel.setText(ex.getMessage());
        } catch (Exception ex) {
            errorLabel.setText("Could not create shipment: " + safeMessage(ex));
            ex.printStackTrace();
        }
    }

    private String buildShipmentSummary(String address, double weight, double distance,
                                        String courier, String service, int days,
                                        LocalDate deliveryDate, double cost) {
        return "Sender: " + senderField.getText().trim() + "\n" +
                "Sender address: " + address + "\n" +
                "Receiver: " + receiverField.getText().trim() + "\n" +
                "Customer email: " + customerEmailField.getText().trim() + "\n\n" +
                "Parcel: " + descField.getText().trim() + "\n" +
                "Weight: " + weight + " kg\n" +
                "Distance: " + distance + " km\n" +
                "Courier: " + courier + "\n" +
                "Shipping type: " + typeBox.getValue() + "\n" +
                "Services: " + service + "\n" +
                "Estimated delivery: " + days + " day(s)\n" +
                "Delivery date: " + deliveryDate.format(DATE_FORMAT) + "\n" +
                "Total cost: " + money(cost);
    }

    private void saveShipment(shipment newShipment, Quote quote) {
        boolean saved = shipmentDao.addShipment(newShipment);
        if (!saved) {
            errorLabel.setText("The shipment could not be saved. Please try again.");
            return;
        }

        // The DAO assigns the database ID and tracking number after a successful insert.
        quote.courier().shipparcel();

        shipments.add(newShipment);
        rows.add(toRow(newShipment));

        showAlert(Alert.AlertType.INFORMATION, "Shipment Saved",
                "Shipment created successfully.\nShipment ID: " + newShipment.getId() +
                        "\nTracking number: " + Objects.toString(newShipment.getTrackingNumber(), "-"));
        clearForm();
    }

    // ==================== LOAD SHIPMENTS ====================

    private void loadShipments() {
        rows.clear();
        shipments.clear();

        if (currentUser == null) return;

        List<shipment> loaded = shipmentDao.getAllShipments_forspecific_marchent(currentUser.getId());
        if (loaded == null) return;

        for (shipment item : loaded) {
            if (item != null) {
                shipments.add(item);
                rows.add(toRow(item));
            }
        }
    }

    private Row toRow(shipment item) {
        String courierName = item.getCourier() == null
                ? "-"
                : item.getCourier().get_courier_name();

        String service = item.getServiceDescription();
        if (service == null || service.isBlank()) {
            service = Objects.toString(item.getShippingType(), "-");
        }

        return new Row(
                item.getId(),
                Objects.toString(item.getSenderName(), "-"),
                Objects.toString(item.getRecieverName(), "-"),
                courierName,
                service,
                money(item.getCost()),
                String.valueOf(item.getDeliveryDays()),
                formatDate(item.getDeliveryDate())
        );
    }

    // ==================== GENERATE SHIPPING LABEL ====================

    private void generateShippingLabel() {
        Row selected = shipmentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Select Shipment", "Please select a shipment first.");
            return;
        }

        shipment selectedShipment = findShipment(selected.id());
        if (selectedShipment == null) {
            showAlert(Alert.AlertType.ERROR, "Shipment Not Found", "The selected shipment could not be found.");
            return;
        }

        String trackingNumber = selectedShipment.getTrackingNumber();
        if (trackingNumber == null || trackingNumber.isBlank()) {
            trackingNumber = String.format(Locale.US, "TRK-%06d", selectedShipment.getId());
        }

        String courierName = selectedShipment.getCourier() == null
                ? "-"
                : selectedShipment.getCourier().get_courier_name();
        String service = selectedShipment.getServiceDescription();
        if (service == null || service.isBlank()) {
            service = Objects.toString(selectedShipment.getShippingType(), "-");
        }

        Stage labelStage = new Stage();
        Label title = UIHelper.createTitle("SHIPPING LABEL");
        Label tracking = new Label("Tracking Number: " + trackingNumber);
        tracking.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #263B55;");

        VBox labelContent = UIHelper.createVBox(12);
        labelContent.getChildren().addAll(
                title,
                tracking,
                new Separator(),
                new Label("FROM: " + selectedShipment.getSenderName()),
                new Label("TO: " + selectedShipment.getRecieverName()),
                new Label("Address: " + selectedShipment.getDeliveryAddress()),
                new Label("Courier: " + courierName),
                new Label("Service: " + service),
                new Label("Parcel: " + selectedShipment.getDescription()),
                new Label("Delivery date: " + formatDate(selectedShipment.getDeliveryDate())),
                new Label("Cost: " + money(selectedShipment.getCost()))
        );
        UIHelper.styleCard(labelContent);

        BorderPane root = new BorderPane(labelContent);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #F4F7FC;");
        labelStage.setTitle("Shipping Label - " + trackingNumber);
        labelStage.setScene(new Scene(root, 430, 460));
        labelStage.show();
    }

    // ==================== PROTOTYPE: DUPLICATE SHIPMENT ====================

    private void duplicateShipment() {
        Row selected = shipmentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Select Shipment", "Please select a shipment to duplicate.");
            return;
        }

        shipment original = findShipment(selected.id());
        if (original == null) {
            showAlert(Alert.AlertType.ERROR, "Shipment Not Found", "The selected shipment could not be found.");
            return;
        }

        shipment copy = original.copy();
        copy.setId(0);
        copy.setTrackingNumber(null);

        senderField.setText(Objects.toString(copy.getSenderName(), ""));
        receiverField.setText(Objects.toString(copy.getRecieverName(), ""));
        customerEmailField.setText(Objects.toString(original.getCustomer_email(), ""));
        descField.setText(Objects.toString(copy.getDescription(), ""));
        weightField.setText(String.valueOf(copy.getWeight()));
        distanceField.setText(String.valueOf(copy.getDistance()));

        String existingAddress = copy.getDeliveryAddress();
        boolean addressFound = false;
        for (Address address : senderAddressBox.getItems()) {
            if (address.getFullAddress() != null && existingAddress != null &&
                    address.getFullAddress().equalsIgnoreCase(existingAddress)) {
                senderAddressBox.setValue(address);
                addressFound = true;
                break;
            }
        }
        if (!addressFound) {
            senderAddressBox.getSelectionModel().clearSelection();
        }

        if (copy.getShippingType() != null && strategies.containsKey(copy.getShippingType())) {
            typeBox.setValue(copy.getShippingType());
        } else {
            typeBox.setValue("Standard");
        }

        String courierName = copy.getCourier() == null
                ? null
                : copy.getCourier().get_courier_name();
        if (courierName != null && courierBox.getItems().contains(courierName)) {
            courierBox.setValue(courierName);
        }

        fragileCheck.setSelected(copy.isFragile());
        insuranceCheck.setSelected(copy.isInsurance());

        updatePreview();
        showAlert(Alert.AlertType.INFORMATION, "Shipment Duplicated",
                "Shipment details were copied into the form. Review them and click Create Shipment to save the new shipment.");
    }

    // ==================== CONSOLIDATE SHIPMENTS ====================

    private void consolidateParcels() {
        List<Row> selectedRows = new ArrayList<>(shipmentTable.getSelectionModel().getSelectedItems());
        if (selectedRows.size() < 2) {
            showAlert(Alert.AlertType.WARNING, "Select Parcels", "Select at least two shipments to consolidate.");
            return;
        }

        List<shipment> selectedParcels = new ArrayList<>();
        for (Row row : selectedRows) {
            shipment item = findShipment(row.id());
            if (item == null) {
                showAlert(Alert.AlertType.ERROR, "Shipment Not Found",
                        "One of the selected shipments could not be found.");
                return;
            }
            selectedParcels.add(item);
        }

        shipment first = selectedParcels.get(0);
        String sender = first.getSenderName();
        String receiver = first.getRecieverName();
        String address = first.getDeliveryAddress();
        String courier = courierName(first);

        for (shipment item : selectedParcels) {
            if (!same(sender, item.getSenderName()) ||
                    !same(receiver, item.getRecieverName()) ||
                    !same(address, item.getDeliveryAddress()) ||
                    !same(courier, courierName(item))) {
                showAlert(Alert.AlertType.WARNING, "Cannot Consolidate",
                        "Selected shipments must have the same sender, receiver, delivery address, and courier.");
                return;
            }
        }

        int consolidatedId = consolidatedShipments.size() + 1;
        ConsolidatedShipment consolidated = new ConsolidatedShipment(consolidatedId, selectedParcels);
        consolidatedShipments.add(consolidated);

        StringBuilder summary = new StringBuilder();
        summary.append("Consolidated Shipment: CONS-").append(consolidated.getId()).append("\n")
                .append("Sender: ").append(sender).append("\n")
                .append("Receiver: ").append(receiver).append("\n")
                .append("Delivery address: ").append(address).append("\n")
                .append("Courier: ").append(courier).append("\n\n")
                .append("Parcels:\n");

        for (shipment item : selectedParcels) {
            summary.append("- ID: ").append(item.getId())
                    .append(" | ").append(item.getDescription())
                    .append(" | Weight: ").append(item.getWeight())
                    .append(" kg\n");
        }

        summary.append("\nTotal parcels: ").append(consolidated.getParcelCount())
                .append("\nTotal weight: ").append(consolidated.getTotalWeight()).append(" kg");

        showAlert(Alert.AlertType.INFORMATION, "Parcels Consolidated", summary.toString());
        shipmentTable.getSelectionModel().clearSelection();
    }

    // ==================== CLEAR + HELPERS ====================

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
        fragileCheck.setSelected(false);
        insuranceCheck.setSelected(false);
        errorLabel.setText("");
        resetPreview();
    }

    private shipment findShipment(int id) {
        for (shipment item : shipments) {
            if (item.getId() == id) return item;
        }
        return null;
    }

    private static String courierName(shipment item) {
        if (item == null || item.getCourier() == null) return "-";
        return Objects.toString(item.getCourier().get_courier_name(), "-");
    }

    private static double parse(TextField field) {
        return Double.parseDouble(field.getText().trim().replace(',', '.'));
    }

    private static String money(double value) {
        return String.format(Locale.US, "%.2f %s", value, CURRENCY);
    }

    private static String formatDate(LocalDate date) {
        return date == null ? "-" : date.format(DATE_FORMAT);
    }

    private static boolean same(String first, String second) {
        String a = first == null ? "" : first.trim();
        String b = second == null ? "" : second.trim();
        return a.equalsIgnoreCase(b);
    }

    private static void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private static String safeMessage(Exception ex) {
        return ex.getMessage() == null
                ? ex.getClass().getSimpleName()
                : ex.getMessage();
    }
}
