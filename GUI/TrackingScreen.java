
package GUI;

import Users.Session;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class TrackingScreen {

    private final String NAVY = "#172D50";
    private final String BLUE = "#2563EB";
    private final String BACKGROUND = "#F4F7FC";
    private final String TEXT = "#1E293B";

    private final VBox resultSection = new VBox(18);

    public void show(Stage stage) {

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + BACKGROUND + ";");

        // =========================
        // Main Content
        // =========================

        VBox content = new VBox(25);
        content.setPadding(new Insets(20, 40, 35, 40));

        // =========================
        // Header
        // =========================

        Label title = new Label("Shipment Tracking");
        title.setFont(Font.font("Arial", 25));
        title.setStyle(
                "-fx-font-weight: bold;" +
                        "-fx-text-fill: white;"
        );

        Label subtitle = new Label("Track your parcels and monitor delivery progress.");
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

        // Add space around the entire header
        BorderPane.setMargin(
                headerPane,
                new Insets(22, 22, 0, 22)
        );


        // =========================
        // Search Card
        // =========================

        VBox searchCard = createSearchCard();

        // =========================
        // Tracking Overview
        // =========================

        Label overviewTitle = new Label("Tracking Overview");
        overviewTitle.setFont(Font.font("Arial", 19));
        overviewTitle.setStyle(
                "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + TEXT + ";"
        );

        HBox overview = new HBox(
                18,
                createStatCard("Total Shipments", "12", "#DBEAFE"),
                createStatCard("In Transit", "5", "#E0F2FE"),
                createStatCard("Delivered", "6", "#DCFCE7")
        );

        overview.setAlignment(Pos.CENTER_LEFT);

        // Add Content
        content.getChildren().addAll(
                searchCard,
                overviewTitle,
                overview,
                resultSection
        );

        // =========================
        // Scroll Pane
        // =========================

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle(
                "-fx-background: " + BACKGROUND +
                        "; -fx-background-color: transparent;"
        );

        root.setTop(headerPane);
        root.setCenter(scrollPane);

        // =========================
        // Stage
        // =========================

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

            showSampleTracking(trackingNumber);
        });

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

    private VBox createStatCard(
            String title,
            String value,
            String backgroundColor
    ) {

        VBox card = new VBox(12);
        card.setPadding(new Insets(22));
        card.setPrefWidth(220);
        card.setMaxWidth(Double.MAX_VALUE);

        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 14;" +
                        "-fx-border-color: #E2E8F0;" +
                        "-fx-border-radius: 14;"
        );

        Label number = new Label(value);
        number.setFont(Font.font("Arial", 27));
        number.setStyle(
                "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + NAVY + ";"
        );

        Label name = new Label(title);
        name.setStyle(
                "-fx-text-fill: #64748B;" +
                        "-fx-font-size: 12px;"
        );

        card.getChildren().addAll(number, name);

        return card;
    }

    // =========================
    // Sample Tracking Data
    // =========================

    private void showSampleTracking(String trackingNumber) {

        resultSection.getChildren().clear();

        // Shipment Overview Card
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

        Label trackingValue = new Label(trackingNumber);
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

        Label status = new Label("IN TRANSIT");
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

        // Shipment Details
        GridPane details = new GridPane();
        details.setHgap(50);
        details.setVgap(20);

        addDetail(details, "SENDER", "Ahmed Mohamed", 0, 0);
        addDetail(details, "RECIPIENT", "Sara Ali", 1, 0);
        addDetail(details, "COURIER", "Fast Express", 0, 1);
        addDetail(details, "ESTIMATED DELIVERY", "18 Dec 2026", 1, 1);
        addDetail(details, "DELIVERY ADDRESS", "Cairo, Egypt", 0, 2);
        addDetail(details, "WEIGHT", "2.5 KG", 1, 2);

        shipmentCard.getChildren().addAll(
                topRow,
                separator,
                details
        );

        // =========================
        // Timeline Card
        // =========================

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

        VBox events = new VBox(0);

        addTimelineEvent(
                events,
                "Shipment Created",
                "Shipment information registered successfully.",
                "14 Dec 2026 - 09:00 AM",
                true,
                false
        );

        addTimelineEvent(
                events,
                "Picked Up",
                "Your parcel was collected by the courier.",
                "14 Dec 2026 - 11:30 AM",
                true,
                false
        );

        addTimelineEvent(
                events,
                "In Transit",
                "Your shipment is currently moving to the destination.",
                "14 Dec 2026 - 03:45 PM",
                true,
                false
        );

        addTimelineEvent(
                events,
                "Out for Delivery",
                "Your parcel will be delivered soon.",
                "Pending",
                false,
                false
        );

        addTimelineEvent(
                events,
                "Delivered",
                "Your shipment has been delivered.",
                "Pending",
                false,
                true
        );

        timelineCard.getChildren().addAll(
                timelineTitle,
                timelineSubtitle,
                new Separator(),
                events
        );

        resultSection.getChildren().addAll(
                shipmentCard,
                timelineCard
        );

        resultSection.setVisible(true);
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

        Label valueLabel = new Label(value);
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
            boolean last
    ) {

        HBox eventRow = new HBox(15);
        eventRow.setAlignment(Pos.TOP_LEFT);

        VBox indicator = new VBox(0);
        indicator.setAlignment(Pos.TOP_CENTER);
        indicator.setPrefWidth(35);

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
                            (completed ? "#2563EB" : "#E2E8F0") + ";"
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
                        "-fx-text-fill: #64748B;"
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
    // Timeline Icons
    // =========================

    private String getTimelineIcon(String title) {

        switch (title) {

            case "Shipment Created":
                return "📦";

            case "Picked Up":
                return "🚚";

            case "In Transit":
                return "📍";

            case "Out for Delivery":
                return "🚛";

            case "Delivered":
                return "🏠";

            default:
                return "●";
        }
    }
}
