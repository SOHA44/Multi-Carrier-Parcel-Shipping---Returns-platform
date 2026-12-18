
package GUI;

import Users.Session;

import Tracking.TrackingProxy;
import Tracking.TrackingEvent;
import Addresses.Address;
import Addresses.AddressService;
import Shipping.shipment;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class TrackingScreen {

    private final String NAVY = "#172D50";
    private final String BLUE = "#2563EB";
    private final String BACKGROUND = "#F4F7FC";
    private final String TEXT = "#1E293B";

    private final Label totalShipmentsValue = new Label("—");
    private final Label inTransitValue = new Label("—");
    private final Label deliveredValue = new Label("—");

    private final AddressService addressService = new AddressService();
    private final VBox resultSection = new VBox(18);

    private final TrackingProxy trackingProxy = new TrackingProxy();

    private final DateTimeFormatter dateFormatter =
            DateTimeFormatter.ofPattern("dd MMM yyyy - hh:mm a");

    // =========================
    // Receiver Address
    // =========================

    private String getReceiverAddress(shipment s) {

        try {
            int customerId = s.getCustomer_id();

            if (customerId > 0) {
                Address customerAddress =
                        addressService.getDefaultAddress(customerId);

                if (customerAddress != null &&
                        customerAddress.getFullAddress() != null &&
                        !customerAddress.getFullAddress().isBlank()) {

                    return customerAddress.getFullAddress();
                }
            }

        } catch (RuntimeException e) {
            e.printStackTrace();
        }

        String savedAddress = s.getDeliveryAddress();

        if (savedAddress == null || savedAddress.isBlank()) {
            return "Address not available";
        }

        return savedAddress;
    }

    // =========================
    // Show Screen
    // =========================

    public void show(Stage stage) {

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + BACKGROUND + ";");

        VBox content = new VBox(25);
        content.setPadding(new Insets(20, 40, 35, 40));

        // Header

        Label title = new Label("Shipment Tracking");
        title.setFont(Font.font("Arial", 25));

        title.setStyle(
                "-fx-font-weight: bold;" +
                        "-fx-text-fill: white;"
        );

        Label subtitle = new Label(
                "Track your parcels and monitor delivery progress."
        );

        subtitle.setStyle(
                "-fx-font-size: 13px;" +
                        "-fx-text-fill: #D6E2F4;"
        );

        VBox header = new VBox(7, title, subtitle);
        header.setPadding(new Insets(22, 25, 22, 25));
        header.setMaxWidth(Double.MAX_VALUE);

        header.setStyle(
                "-fx-background-color: #172D50;" +
                        "-fx-background-radius: 12;"
        );

        // Back Button

        Button backButton = new Button("←  Back");

        backButton.setStyle(
                "-fx-background-color: rgba(255,255,255,0.15);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 7;" +
                        "-fx-border-color: rgba(255,255,255,0.4);" +
                        "-fx-border-radius: 7;" +
                        "-fx-padding: 8 18;" +
                        "-fx-cursor: hand;"
        );

        backButton.setOnAction(e -> {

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

        StackPane headerPane = new StackPane(header, backButton);

        StackPane.setAlignment(backButton, Pos.TOP_RIGHT);
        StackPane.setMargin(backButton, new Insets(22, 25, 0, 0));

        BorderPane.setMargin(
                headerPane,
                new Insets(22, 22, 0, 22)
        );

        // Search Card

        VBox searchCard = createSearchCard();

        // Tracking Overview

        Label overviewTitle = new Label("Tracking Overview");
        overviewTitle.setFont(Font.font("Arial", 19));

        overviewTitle.setStyle(
                "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + TEXT + ";"
        );

        HBox overview = new HBox(
                18,
                createStatCard("Total Shipments", totalShipmentsValue),
                createStatCard("In Transit", inTransitValue),
                createStatCard("Delivered", deliveredValue)
        );

        loadOverviewStatistics();

        overview.setAlignment(Pos.CENTER_LEFT);

        // Result Section

        resultSection.setVisible(false);
        resultSection.setManaged(false);

        content.getChildren().addAll(
                searchCard,
                overviewTitle,
                overview,
                resultSection
        );

        // Scroll Pane

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);

        scrollPane.setStyle(
                "-fx-background: " + BACKGROUND +
                        "; -fx-background-color: transparent;"
        );

        root.setTop(headerPane);
        root.setCenter(scrollPane);

        // Stage

        Scene scene = new Scene(root, 1100, 720);

        stage.setTitle("Shipment Tracking | Multi-Carrier Platform");
        stage.setMinWidth(900);
        stage.setMinHeight(650);
        stage.setScene(scene);
        stage.show();
    }

    // =========================
    // Search Card
    // =========================

    private VBox createSearchCard() {

        VBox card = new VBox(15);
        card.setPadding(new Insets(25));

        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 14;" +
                        "-fx-border-color: #E2E8F0;" +
                        "-fx-border-radius: 14;"
        );

        Label title = new Label("Track Your Shipment");
        title.setFont(Font.font("Arial", 18));

        title.setStyle(
                "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + NAVY + ";"
        );

        Label description = new Label(
                "Enter your tracking number to see the latest shipment updates."
        );

        description.setStyle(
                "-fx-text-fill: #64748B;" +
                        "-fx-font-size: 12px;"
        );

        TextField trackingInput = new TextField();

        trackingInput.setPromptText("e.g. TRK-000125");
        trackingInput.setPrefHeight(43);

        trackingInput.setStyle(
                "-fx-background-color: #F8FAFC;" +
                        "-fx-background-radius: 8;" +
                        "-fx-border-color: #CBD5E1;" +
                        "-fx-border-radius: 8;" +
                        "-fx-font-size: 13px;"
        );

        Button searchButton = new Button("Track Shipment");

        searchButton.setPrefHeight(43);
        searchButton.setPadding(new Insets(0, 25, 0, 25));

        searchButton.setStyle(
                "-fx-background-color: " + BLUE + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 8;" +
                        "-fx-cursor: hand;"
        );

        searchButton.setOnAction(e -> {

            String trackingNumber = trackingInput.getText().trim();

            if (trackingNumber.isEmpty()) {

                new Alert(
                        Alert.AlertType.WARNING,
                        "Please enter a tracking number."
                ).showAndWait();

                return;
            }

            showTracking(trackingNumber);
        });

        trackingInput.setOnAction(e -> searchButton.fire());

        HBox searchRow = new HBox(12, trackingInput, searchButton);

        HBox.setHgrow(trackingInput, Priority.ALWAYS);
        searchRow.setAlignment(Pos.CENTER_LEFT);

        card.getChildren().addAll(
                title,
                description,
                searchRow
        );

        return card;
    }

    // =========================
    // Statistics Card
    // =========================

    private VBox createStatCard(String title, Label valueLabel) {

        VBox card = new VBox(8);
        card.setPadding(new Insets(20));
        card.setAlignment(Pos.CENTER_LEFT);

        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: #e5e7eb;" +
                        "-fx-border-radius: 12;"
        );

        Label titleLabel = new Label(title);

        titleLabel.setStyle(
                "-fx-font-size: 13px;" +
                        "-fx-text-fill: #64748b;"
        );

        valueLabel.setStyle(
                "-fx-font-size: 26px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #172554;"
        );

        card.getChildren().addAll(titleLabel, valueLabel);

        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    // =========================
    // Real Shipment Tracking
    // =========================

    private void showTracking(String trackingNumber) {

        resultSection.getChildren().clear();

        try {

            shipment s = trackingProxy.trackShipment(trackingNumber);

            if (s == null) {
                showError("Shipment not found.");
                return;
            }

            List<TrackingEvent> events =
                    trackingProxy.getTrackingHistory(s.getId());

            VBox shipmentCard = createShipmentCard(s);

            VBox timelineCard = createTimelineCard(events);

            resultSection.getChildren().addAll(
                    shipmentCard,
                    timelineCard
            );

            resultSection.setVisible(true);
            resultSection.setManaged(true);

        } catch (SecurityException ex) {

            showError(ex.getMessage());

        } catch (IllegalArgumentException ex) {

            showError(ex.getMessage());

        } catch (Exception ex) {

            ex.printStackTrace();

            showError(
                    "An error occurred while retrieving shipment information."
            );
        }
    }

    // =========================
    // Error Message
    // =========================

    private void showError(String message) {

        resultSection.getChildren().clear();

        Label error = new Label(message);

        error.setWrapText(true);
        error.setStyle(
                "-fx-text-fill: #DC2626;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;"
        );

        VBox errorCard = new VBox(error);

        errorCard.setPadding(new Insets(22));

        errorCard.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 14;" +
                        "-fx-border-color: #FECACA;" +
                        "-fx-border-radius: 14;"
        );

        resultSection.getChildren().add(errorCard);

        resultSection.setVisible(true);
        resultSection.setManaged(true);
    }

    // =========================
    // Shipment Overview Card
    // =========================

    private VBox createShipmentCard(shipment s) {

        VBox shipmentCard = new VBox(16);
        shipmentCard.setPadding(new Insets(25));

        shipmentCard.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 14;" +
                        "-fx-border-color: #E2E8F0;" +
                        "-fx-border-radius: 14;"
        );

        HBox topRow = new HBox();
        topRow.setAlignment(Pos.CENTER_LEFT);

        VBox shipmentInfo = new VBox(6);

        Label trackingLabel = new Label("TRACKING NUMBER");

        trackingLabel.setStyle(
                "-fx-text-fill: #64748B;" +
                        "-fx-font-size: 11px;"
        );

        Label trackingValue = new Label(
                String.valueOf(s.getTrackingNumber())
        );

        trackingValue.setStyle(
                "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #172554;"
        );

        shipmentInfo.getChildren().addAll(
                trackingLabel,
                trackingValue
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        String currentStatus = formatStatus(s.getStatus());

        Label status = new Label(currentStatus);

        status.setPadding(new Insets(8, 14, 8, 14));

        status.setStyle(
                "-fx-background-color: #DBEAFE;" +
                        "-fx-text-fill: #1D4ED8;" +
                        "-fx-background-radius: 20;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 11px;"
        );

        topRow.getChildren().addAll(
                shipmentInfo,
                spacer,
                status
        );

        Separator separator = new Separator();

        GridPane details = new GridPane();

        details.setHgap(50);
        details.setVgap(20);

        addDetail(details, "SENDER", s.getSenderName(), 0, 0);
        addDetail(details, "RECIPIENT", s.getRecieverName(), 1, 0);
        addDetail(details, "COURIER", String.valueOf(s.getCourier()), 0, 1);
        addDetail(details, "DELIVERY DATE", String.valueOf(s.getDeliveryDate()), 1, 1);
        addDetail(details, "RECEIVER ADDRESS", getReceiverAddress(s), 0, 2);
        addDetail(details, "WEIGHT", s.getWeight() + " KG", 1, 2);

        shipmentCard.getChildren().addAll(
                topRow,
                separator,
                details
        );

        return shipmentCard;
    }

    // =========================
    // Find Event For Stage
    // =========================

    private TrackingEvent findEventForStage(
            List<TrackingEvent> events,
            String stage
    ) {

        if (events == null) {
            return null;
        }

        TrackingEvent matchingEvent = null;

        for (TrackingEvent event : events) {

            if (event.getStatus() == null) {
                continue;
            }

            String status = event.getStatus()
                    .replace(" ", "_")
                    .replace("-", "_")
                    .toUpperCase();

            if (status.equals(stage)) {
                matchingEvent = event;
            }
        }

        return matchingEvent;
    }

    // =========================
    // Tracking Timeline Card
    // =========================

    private VBox createTimelineCard(List<TrackingEvent> events) {

        VBox timelineCard = new VBox(20);
        timelineCard.setPadding(new Insets(25));

        timelineCard.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 14;" +
                        "-fx-border-color: #E2E8F0;" +
                        "-fx-border-radius: 14;"
        );

        Label timelineTitle = new Label("Tracking Timeline");

        timelineTitle.setStyle(
                "-fx-font-size: 19px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #172554;"
        );

        Label timelineSubtitle = new Label(
                "Follow your shipment journey."
        );

        timelineSubtitle.setStyle(
                "-fx-text-fill: #64748B;" +
                        "-fx-font-size: 12px;"
        );

        String[] stages = {
                "SHIPMENT_CREATED",
                "PICKED_UP",
                "IN_TRANSIT",
                "OUT_FOR_DELIVERY",
                "DELIVERED"
        };

        String[] stageTitles = {
                "Shipment Created",
                "Picked Up",
                "In Transit",
                "Out For Delivery",
                "Delivered"
        };

        VBox eventContainer = new VBox(0);

        int lastCompletedIndex = -1;

        if (events != null) {

            for (int i = 0; i < stages.length; i++) {

                if (findEventForStage(events, stages[i]) != null) {
                    lastCompletedIndex = i;
                }
            }
        }

        for (int i = 0; i < stages.length; i++) {

            TrackingEvent event = events == null
                    ? null
                    : findEventForStage(events, stages[i]);

            boolean completed = event != null;

            String description;
            String eventDate;

            if (completed) {

                description = event.getDescription() == null
                        ? "Stage completed successfully."
                        : event.getDescription();

                if (event.getLocation() != null &&
                        !event.getLocation().isBlank()) {

                    description += " | Location: " + event.getLocation();
                }

                eventDate = event.getEventTime() != null
                        ? event.getEventTime().format(dateFormatter)
                        : "Date unavailable";

            } else {

                description = "This stage has not been completed yet.";
                eventDate = "Waiting for update";
            }

            boolean lineCompleted = i < lastCompletedIndex;

            addTimelineEvent(
                    eventContainer,
                    stageTitles[i],
                    description,
                    eventDate,
                    completed,
                    lineCompleted,
                    i == stages.length - 1
            );
        }

        timelineCard.getChildren().addAll(
                timelineTitle,
                timelineSubtitle,
                new Separator(),
                eventContainer
        );

        return timelineCard;
    }

    // =========================
    // Shipment Details
    // =========================

    private void addDetail(
            GridPane grid,
            String title,
            String value,
            int column,
            int row
    ) {

        VBox detail = new VBox(6);

        Label titleLabel = new Label(title);

        titleLabel.setStyle(
                "-fx-text-fill: #94A3B8;" +
                        "-fx-font-size: 10px;" +
                        "-fx-font-weight: bold;"
        );

        Label valueLabel = new Label(
                value == null || value.isBlank()
                        ? "Not available"
                        : value
        );

        valueLabel.setWrapText(true);

        valueLabel.setStyle(
                "-fx-text-fill: #1E293B;" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;"
        );

        detail.getChildren().addAll(
                titleLabel,
                valueLabel
        );

        grid.add(detail, column, row);
    }

    // =========================
    // Timeline Events
    // =========================

    private void addTimelineEvent(
            VBox container,
            String title,
            String description,
            String date,
            boolean completed,
            boolean lineCompleted,
            boolean last
    ) {

        HBox eventRow = new HBox(15);
        eventRow.setAlignment(Pos.TOP_LEFT);

        VBox indicator = new VBox(0);

        indicator.setAlignment(Pos.TOP_CENTER);
        indicator.setPrefWidth(42);

        String icon = getTimelineIcon(title);

        Label circle = new Label(icon);

        circle.setMinSize(42, 42);
        circle.setPrefSize(42, 42);
        circle.setAlignment(Pos.CENTER);

        circle.setStyle(
                "-fx-background-color: " +
                        (completed ? "#DBEAFE" : "#F1F5F9") + ";" +
                        "-fx-text-fill: " +
                        (completed ? "#1D4ED8" : "#94A3B8") + ";" +
                        "-fx-background-radius: 14;" +
                        "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-border-color: " +
                        (completed ? "#BFDBFE" : "#E2E8F0") + ";" +
                        "-fx-border-radius: 14;" +
                        "-fx-border-width: 1.5;"
        );

        indicator.getChildren().add(circle);

        if (!last) {

            Region line = new Region();

            line.setMinHeight(55);
            line.setPrefWidth(2);

            line.setStyle(
                    "-fx-background-color: " +
                            (lineCompleted ? "#2563EB" : "#E2E8F0") + ";"
            );

            indicator.getChildren().add(line);
        }

        VBox eventInfo = new VBox(6);

        Label eventTitle = new Label(title);

        eventTitle.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " +
                        (completed ? "#172554" : "#94A3B8") + ";"
        );

        Label eventDescription = new Label(description);

        eventDescription.setWrapText(true);

        eventDescription.setStyle(
                "-fx-font-size: 12px;" +
                        "-fx-text-fill: " +
                        (completed ? "#64748B" : "#A1A1AA") + ";"
        );

        Label eventDate = new Label(date);

        eventDate.setStyle(
                "-fx-font-size: 11px;" +
                        "-fx-text-fill: #94A3B8;"
        );

        eventInfo.getChildren().addAll(
                eventTitle,
                eventDescription,
                eventDate
        );

        eventRow.getChildren().addAll(
                indicator,
                eventInfo
        );

        container.getChildren().add(eventRow);
    }

    // =========================
    // Format Status
    // =========================

    private String formatStatus(String status) {

        if (status == null || status.isBlank()) {
            return "Unknown Status";
        }

        String formatted = status
                .replace("_", " ")
                .toLowerCase();

        String[] words = formatted.split(" ");

        StringBuilder result = new StringBuilder();

        for (String word : words) {

            if (word.isEmpty()) {
                continue;
            }

            result.append(
                    Character.toUpperCase(word.charAt(0))
            );

            result.append(word.substring(1));
            result.append(" ");
        }

        return result.toString().trim();
    }

    // =========================
    // Timeline Icons
    // =========================

    private String getTimelineIcon(String title) {

        String status = title.toLowerCase();

        if (status.contains("created")) {
            return "📦";
        }

        if (status.contains("picked")) {
            return "🚚";
        }

        if (status.contains("transit")) {
            return "📍";
        }

        if (status.contains("delivery")) {
            return "🚛";
        }

        if (status.contains("delivered")) {
            return "🏠";
        }

        return "●";
    }

    // =========================
    // Overview Statistics
    // =========================

    private void loadOverviewStatistics() {

        try {

            List<shipment> shipments =
                    trackingProxy.getAccessibleShipments();

            int total = shipments.size();
            int inTransit = 0;
            int delivered = 0;

            for (shipment s : shipments) {

                if (s.getStatus() == null) {
                    continue;
                }

                String status = s.getStatus()
                        .replace("_", " ")
                        .replace("-", " ")
                        .trim()
                        .toLowerCase();

                if (status.equals("in transit")) {
                    inTransit++;
                }

                if (status.equals("delivered")) {
                    delivered++;
                }
            }

            totalShipmentsValue.setText(String.valueOf(total));
            inTransitValue.setText(String.valueOf(inTransit));
            deliveredValue.setText(String.valueOf(delivered));

        } catch (Exception e) {

            totalShipmentsValue.setText("—");
            inTransitValue.setText("—");
            deliveredValue.setText("—");

            e.printStackTrace();
        }
    }
}
