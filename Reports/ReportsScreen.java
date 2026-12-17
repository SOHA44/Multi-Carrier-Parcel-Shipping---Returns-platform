package Reports;

import Users.Session;
import Users.User;
import Users.UserRole;
import GUI.AdminDashboard;
import GUI.MerchantDashboard;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

public class ReportsScreen {

    private final ReportsDAO reportsDAO = new ReportsDAO();
    private final boolean merchantView;

    private Label totalValue;
    private Label costValue;
    private Label deliveredValue;
    private Label deliveryRateValue;
    private Label pendingValue;
    private Label pickedUpValue;
    private Label inTransitValue;
    private Label outForDeliveryValue;
    private Label shipmentCreatedValue;
    private Label processingValue;
    private Label shippedValue;
    private Label returnedValue;
    private Label failedValue;
    private Label cancelledValue;
    private Label toBeReturnedValue;
    private Label returnsValue;
    private Label claimsValue;

    private TableView<ReportsDAO.CourierReport> courierTable;
    private List<ReportsDAO.CourierReport> currentCourierReports;

    public ReportsScreen(boolean merchantView) {
        this.merchantView = merchantView;
    }

    public void show(Stage stage) {
        String titleText;
        if (merchantView) {
            titleText = "My Shipping Reports";
        } else {
            titleText = "Reports & Analytics";
        }
        Label title = new Label(titleText);
        title.setStyle("-fx-font-size: 25px; -fx-font-weight: bold; -fx-text-fill: #263B55;");

        Label subtitle = new Label(merchantView
                ? "A summary of your shipments, costs and delivery performance."
                : "Shipping costs and delivery performance across all merchants.");
        subtitle.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748B;");

        VBox heading = new VBox(5, title, subtitle);

        Button backButton = new Button("Back");
        styleSecondary(backButton);
        backButton.setOnAction(e -> goBack(stage));

        Button refreshButton = new Button("Refresh");
        stylePrimary(refreshButton);
        refreshButton.setOnAction(e -> loadReports());

        Button exportButton = new Button("Export PDF");
        styleSecondary(exportButton);
        exportButton.setOnAction(e -> exportPdf(stage));

        HBox actions = new HBox(9, refreshButton, exportButton);
        actions.setAlignment(Pos.CENTER_RIGHT);

        BorderPane header = new BorderPane();
        header.setLeft(heading);
        header.setRight(new VBox(8, backButton, actions));
        BorderPane.setAlignment(heading, Pos.CENTER_LEFT);

        totalValue = new Label("0");
        costValue = new Label("EGP 0.00");
        deliveredValue = new Label("0");
        deliveryRateValue = new Label("0%");
        pendingValue = new Label("0");
        pickedUpValue = new Label("0");
        inTransitValue = new Label("0");
        outForDeliveryValue = new Label("0");
        shipmentCreatedValue = new Label("0");
        processingValue = new Label("0");
        shippedValue = new Label("0");
        returnedValue = new Label("0");
        failedValue = new Label("0");
        cancelledValue = new Label("0");
        toBeReturnedValue = new Label("0");
        returnsValue = new Label("0");
        claimsValue = new Label("0");

        GridPane cards = new GridPane();
        cards.setHgap(14);
        cards.setVgap(14);

        cards.add(card("Total Shipments", totalValue, "#EAF2FF"), 0, 0);
        cards.add(card("Total Shipping Cost", costValue, "#EAF7F1"), 1, 0);
        cards.add(card("Delivered", deliveredValue, "#EAF7F1"), 2, 0);
        cards.add(card("Delivery Success Rate", deliveryRateValue, "#F2EEFF"), 3, 0);

        cards.add(card("Shipment Created", shipmentCreatedValue, "#EAF2FF"), 0, 1);
        cards.add(card("Processing", processingValue, "#FFF7E8"), 1, 1);
        cards.add(card("Pending", pendingValue, "#FFF7E8"), 2, 1);
        cards.add(card("Picked Up", pickedUpValue, "#EAF7F1"), 3, 1);

        cards.add(card("Shipped", shippedValue, "#EAF2FF"), 0, 2);
        cards.add(card("In Transit", inTransitValue, "#EAF2FF"), 1, 2);
        cards.add(card("Out for Delivery", outForDeliveryValue, "#FFF7E8"), 2, 2);
        cards.add(card("Returned", returnedValue, "#FFF0F0"), 3, 2);

        cards.add(card("Failed / Exceptions", failedValue, "#FFF0F0"), 0, 3);
        cards.add(card("Cancelled", cancelledValue, "#FFF0F0"), 1, 3);
        cards.add(card("To Be Returned (Accepted)", toBeReturnedValue, "#F2EEFF"), 2, 3);

        for (int i = 0; i < 4; i++) {
            javafx.scene.layout.ColumnConstraints cc =
                    new javafx.scene.layout.ColumnConstraints();
            cc.setPercentWidth(25);
            cc.setHgrow(Priority.ALWAYS);
            cards.getColumnConstraints().add(cc);
        }

        Label courierTitle = new Label("Courier Performance Comparison");
        courierTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #263B55;");

        courierTable = createCourierTable();

        Label requestsTitle = new Label("Returns & Claims Overview");
        requestsTitle.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #263B55;");

        HBox requestStats = new HBox(25,
                statistic("Return Requests", returnsValue),
                statistic("Claims", claimsValue));
        requestStats.setPadding(new Insets(15));
        requestStats.setStyle(cardStyle("#FFFFFF"));

        VBox content = new VBox(
                18, header, cards, courierTitle, courierTable, requestsTitle, requestStats
        );
        content.setPadding(new Insets(22));

        javafx.scene.control.ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(javafx.scene.control.ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background: #F3F7FA; -fx-background-color: #F3F7FA;");

        BorderPane root = new BorderPane(scrollPane);
        root.setStyle("-fx-background-color: #F3F7FA;");

        stage.setTitle("Reports & Analytics");
        stage.setMinWidth(950);
        stage.setMinHeight(700);
        stage.setScene(new Scene(root, 1150, 900));

        loadReports();
        stage.show();
    }

    private VBox card(String title, Label value, String color) {
        Label heading = new Label(title);
        heading.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748B;");
        value.setStyle("-fx-font-size: 23px; -fx-font-weight: bold; -fx-text-fill: #263B55;");

        VBox box = new VBox(10, heading, value);
        box.setPadding(new Insets(17));
        box.setMinHeight(95);
        box.setMaxWidth(Double.MAX_VALUE);
        box.setStyle(cardStyle(color));
        return box;
    }

    private VBox statistic(String title, Label value) {
        Label label = new Label(title);
        label.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");
        value.setStyle("-fx-text-fill: #263B55; -fx-font-size: 21px; -fx-font-weight: bold;");
        return new VBox(6, label, value);
    }

    private String cardStyle(String color) {
        return "-fx-background-color: " + color + ";" +
                "-fx-background-radius: 12;" +
                "-fx-border-radius: 12;" +
                "-fx-border-color: #E1E8F0;";
    }

    private TableView<ReportsDAO.CourierReport> createCourierTable() {
        TableView<ReportsDAO.CourierReport> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<ReportsDAO.CourierReport, String> courier =
                column("Courier", r -> r.getCourier());
        TableColumn<ReportsDAO.CourierReport, String> shipments =
                column("Shipments", r -> String.valueOf(r.getShipments()));
        TableColumn<ReportsDAO.CourierReport, String> delivered =
                column("Delivered", r -> String.valueOf(r.getDelivered()));
        TableColumn<ReportsDAO.CourierReport, String> rate =
                column("Success Rate", r -> String.format(Locale.US, "%.1f%%", r.getDeliveryRate()));
        TableColumn<ReportsDAO.CourierReport, String> totalCost =
                column("Total Cost", r -> String.format(Locale.US, "EGP %.2f", r.getTotalCost()));
        TableColumn<ReportsDAO.CourierReport, String> averageCost =
                column("Avg. Cost", r -> String.format(Locale.US, "EGP %.2f", r.getAverageCost()));

        table.getColumns().addAll(
                courier, shipments, delivered, rate, totalCost, averageCost
        );
        table.setPrefHeight(230);
        table.setPlaceholder(new Label("No shipment data available."));
        return table;
    }

    private TableColumn<ReportsDAO.CourierReport, String> column(
            String title,
            java.util.function.Function<ReportsDAO.CourierReport, String> value) {
        TableColumn<ReportsDAO.CourierReport, String> column = new TableColumn<>(title);
        column.setCellValueFactory(data ->
                new SimpleStringProperty(value.apply(data.getValue())));
        return column;
    }

    private void loadReports() {
        try {
            Integer merchantId = getMerchantId();
            ReportsDAO.Summary summary = reportsDAO.getSummary(merchantId);

            totalValue.setText(String.valueOf(summary.getTotalShipments()));
            costValue.setText(String.format(Locale.US, "EGP %.2f", summary.getTotalShippingCost()));
            deliveredValue.setText(String.valueOf(summary.getDelivered()));
            deliveryRateValue.setText(String.format(Locale.US, "%.1f%%", summary.getDeliveryRate()));

            pendingValue.setText(String.valueOf(summary.getPending()));
            pickedUpValue.setText(String.valueOf(summary.getPickedUp()));
            inTransitValue.setText(String.valueOf(summary.getInTransit()));
            outForDeliveryValue.setText(String.valueOf(summary.getOutForDelivery()));
            shipmentCreatedValue.setText(String.valueOf(summary.getShipmentCreated()));
            processingValue.setText(String.valueOf(summary.getProcessing()));
            shippedValue.setText(String.valueOf(summary.getShipped()));
            returnedValue.setText(String.valueOf(summary.getReturned()));
            failedValue.setText(String.valueOf(summary.getFailed()));
            cancelledValue.setText(String.valueOf(summary.getCancelled()));
            toBeReturnedValue.setText(String.valueOf(summary.getToBeReturned()));

            returnsValue.setText(String.valueOf(summary.getReturnRequests()));
            claimsValue.setText(String.valueOf(summary.getClaims()));

            currentCourierReports = reportsDAO.getCourierReports(merchantId);
            courierTable.setItems(FXCollections.observableArrayList(currentCourierReports));

        } catch (SQLException | RuntimeException e) {
            showError("Could not load reports", e.getMessage());
        }
    }

    private Integer getMerchantId() {
        if (!merchantView) {
            return null;
        }

        User user = Session.get();
        if (user == null) {
            return -1;
        }
        return user.getId();
    }

    private void exportPdf(Stage stage) {
        if (currentCourierReports == null) {
            return;
        }

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Save PDF Report");
        chooser.setInitialFileName("shipping-reports.pdf");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("PDF files", "*.pdf"));

        File file = chooser.showSaveDialog(stage);
        if (file == null) {
            return;
        }

        if (!file.getName().toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            file = new File(file.getParentFile(), file.getName() + ".pdf");
        }

        try {
            ReportsDAO.Summary summary = reportsDAO.getSummary(getMerchantId());
            List<String> lines = new java.util.ArrayList<>();

            if (merchantView) {
                lines.add("MY SHIPPING REPORT");
            } else {
                lines.add("SHIPPING REPORTS & ANALYTICS");
            }
            lines.add("Generated: " +
                    java.time.LocalDateTime.now().toString().replace('T', ' '));
            lines.add("");
            lines.add("SHIPMENT SUMMARY");
            lines.add("Total shipments: " + summary.getTotalShipments());
            lines.add("Total shipping cost: EGP " +
                    String.format(Locale.US, "%.2f", summary.getTotalShippingCost()));
            lines.add("Shipment Created: " + summary.getShipmentCreated());
            lines.add("Processing: " + summary.getProcessing());
            lines.add("Pending: " + summary.getPending());
            lines.add("Picked Up: " + summary.getPickedUp());
            lines.add("Shipped: " + summary.getShipped());
            lines.add("In Transit: " + summary.getInTransit());
            lines.add("Out for Delivery: " + summary.getOutForDelivery());
            lines.add("Delivered: " + summary.getDelivered());
            lines.add("Returned: " + summary.getReturned());
            lines.add("Failed / Exceptions: " + summary.getFailed());
            lines.add("Cancelled: " + summary.getCancelled());
            lines.add("To Be Returned (Accepted Requests): " + summary.getToBeReturned());
            lines.add("Delivery success rate: " +
                    String.format(Locale.US, "%.1f%%", summary.getDeliveryRate()));
            lines.add("Total return requests: " + summary.getReturnRequests());
            lines.add("Total claims: " + summary.getClaims());
            lines.add("");
            lines.add("COURIER PERFORMANCE");
            lines.add("Courier | Shipments | Delivered | Success Rate | Total Cost | Avg Cost");
            lines.add("--------------------------------------------------------------------------");

            for (ReportsDAO.CourierReport report : currentCourierReports) {
                lines.add(String.format(Locale.US,
                        "%s | %d | %d | %.1f%% | EGP %.2f | EGP %.2f",
                        report.getCourier(),
                        report.getShipments(),
                        report.getDelivered(),
                        report.getDeliveryRate(),
                        report.getTotalCost(),
                        report.getAverageCost()));
            }

            writeSimplePdf(file, lines);
            new Alert(Alert.AlertType.INFORMATION,
                    "PDF report saved successfully:\n" + file.getAbsolutePath()).showAndWait();

        } catch (SQLException | IOException e) {
            showError("PDF export failed", e.getMessage());
        }
    }

    // Creates a basic one-page PDF using only Java standard libraries.
    private void writeSimplePdf(File file, List<String> lines) throws IOException {
        StringBuilder content = new StringBuilder();
        content.append("BT\n/F1 10 Tf\n50 790 Td\n14 TL\n");

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);

            if (i == 0) {
                content.append("/F1 16 Tf\n");
            } else if (line.equals("SHIPMENT SUMMARY") ||
                    line.equals("COURIER PERFORMANCE")) {
                content.append("/F1 12 Tf\n");
            } else {
                content.append("/F1 9 Tf\n");
            }

            content.append('(')
                    .append(escapePdfText(toPdfAscii(line)))
                    .append(") Tj\nT*\n");
        }

        content.append("ET");

        byte[] stream = content.toString().getBytes(StandardCharsets.ISO_8859_1);
        java.util.List<byte[]> objects = new java.util.ArrayList<>();

        objects.add("<< /Type /Catalog /Pages 2 0 R >>".getBytes(StandardCharsets.ISO_8859_1));
        objects.add("<< /Type /Pages /Kids [3 0 R] /Count 1 >>".getBytes(StandardCharsets.ISO_8859_1));
        objects.add(("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] " +
                "/Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >>")
                .getBytes(StandardCharsets.ISO_8859_1));
        objects.add("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>"
                .getBytes(StandardCharsets.ISO_8859_1));

        java.io.ByteArrayOutputStream streamObject = new java.io.ByteArrayOutputStream();
        streamObject.write(("<< /Length " + stream.length + " >>\nstream\n")
                .getBytes(StandardCharsets.ISO_8859_1));
        streamObject.write(stream);
        streamObject.write("\nendstream".getBytes(StandardCharsets.ISO_8859_1));
        objects.add(streamObject.toByteArray());

        try (FileOutputStream out = new FileOutputStream(file)) {
            java.io.ByteArrayOutputStream pdf = new java.io.ByteArrayOutputStream();
            pdf.write("%PDF-1.4\n".getBytes(StandardCharsets.ISO_8859_1));

            java.util.List<Integer> offsets = new java.util.ArrayList<>();
            offsets.add(0);

            for (int i = 0; i < objects.size(); i++) {
                offsets.add(pdf.size());
                pdf.write(((i + 1) + " 0 obj\n").getBytes(StandardCharsets.ISO_8859_1));
                pdf.write(objects.get(i));
                pdf.write("\nendobj\n".getBytes(StandardCharsets.ISO_8859_1));
            }

            int xrefOffset = pdf.size();
            pdf.write(("xref\n0 " + (objects.size() + 1) + "\n")
                    .getBytes(StandardCharsets.ISO_8859_1));
            pdf.write("0000000000 65535 f \n".getBytes(StandardCharsets.ISO_8859_1));

            for (int i = 1; i < offsets.size(); i++) {
                pdf.write(String.format(Locale.US, "%010d 00000 n \n", offsets.get(i))
                        .getBytes(StandardCharsets.ISO_8859_1));
            }

            pdf.write(("trailer\n<< /Size " + (objects.size() + 1) +
                    " /Root 1 0 R >>\nstartxref\n" + xrefOffset +
                    "\n%%EOF").getBytes(StandardCharsets.ISO_8859_1));
            pdf.writeTo(out);
        }
    }

    private String toPdfAscii(String value) {
        return value.replace("–", "-")
                .replace("—", "-")
                .replace("’", "'")
                .replace("“", "\"")
                .replace("”", "\"")
                .replaceAll("[^\\x20-\\x7E]", "?");
    }

    private String escapePdfText(String value) {
        return value.replace("\\", "\\\\")
                .replace("(", "\\(")
                .replace(")", "\\)");
    }

    private void goBack(Stage stage) {
        User user = Session.get();
        if (user == null) {
            return;
        }

        UserRole role = user.getRole();
        if (role == UserRole.MERCHANT) {
            new MerchantDashboard().show(stage);
        } else {
            new AdminDashboard().show(stage);
        }
    }

    private void stylePrimary(Button button) {
        button.setStyle("-fx-background-color: #2867B2; -fx-text-fill: white; " +
                "-fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 9 16;");
    }

    private void styleSecondary(Button button) {
        button.setStyle("-fx-background-color: white; -fx-text-fill: #263B55; " +
                "-fx-border-color: #D5DFEA; -fx-border-radius: 8; " +
                "-fx-background-radius: 8; -fx-padding: 9 16;");
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        if (message == null) {
            alert.setContentText("An unexpected error occurred.");
        } else {
            alert.setContentText(message);
        }
        alert.showAndWait();
    }
}
