package GUI;

import ReturnsClaims.RequestsFacade;
import ReturnsClaims.RequestRecord;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class TrackRequestsPage {

    private final Stage stage;
    private final RequestsFacade facade;
    private final Runnable backAction;

    private TableView<RequestRecord> table;
    private Label messageLabel;

    public TrackRequestsPage(
            Stage stage,
            RequestsFacade facade,
            Runnable backAction
    ) {
        this.stage = stage;
        this.facade = facade;
        this.backAction = backAction;
    }

    public void show() {

        Label title = new Label("Your Requests");
        RequestsUIStyle.styleTitle(title);

        Label subtitle = new Label("View your return requests and claims."
        );
        RequestsUIStyle.styleSubtitle(subtitle);

        table = new TableView<>();

        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        table.setPrefHeight(350);

        TableColumn<RequestRecord, String> typeColumn =
                new TableColumn<>("Type");

        typeColumn.setCellValueFactory(
                new PropertyValueFactory<>("requestType")
        );

        TableColumn<RequestRecord, Integer> idColumn =
                new TableColumn<>("Request ID");

        idColumn.setCellValueFactory(
                new PropertyValueFactory<>("requestId")
        );

        TableColumn<RequestRecord, String> trackingColumn =
                new TableColumn<>("Shipment Number");

        trackingColumn.setCellValueFactory(
                new PropertyValueFactory<>("trackingNumber")
        );

        TableColumn<RequestRecord, String> detailsColumn =
                new TableColumn<>("Reason / Problem");

        detailsColumn.setCellValueFactory(
                new PropertyValueFactory<>("details")
        );

        TableColumn<RequestRecord, String> statusColumn =
                new TableColumn<>("Status");

        statusColumn.setCellValueFactory(
                new PropertyValueFactory<>("status")
        );

        TableColumn<RequestRecord, String> dateColumn =
                new TableColumn<>("Created At");

        dateColumn.setCellValueFactory(
                new PropertyValueFactory<>("createdAt")
        );

        table.getColumns().addAll(typeColumn, idColumn, trackingColumn, detailsColumn, statusColumn, dateColumn);

        Button refreshButton = new Button("Refresh");
        RequestsUIStyle.stylePrimaryButton(refreshButton);

        Button backButton = new Button("Back");
        RequestsUIStyle.styleSecondaryButton(backButton);

        refreshButton.setOnAction(e -> loadRequests());
        backButton.setOnAction(e -> backAction.run());

        messageLabel = new Label();

        VBox card = new VBox(
                15,
                title,
                subtitle,
                table,
                messageLabel,
                refreshButton,
                backButton
        );

        card.setAlignment(Pos.CENTER_LEFT);
        card.setMaxWidth(950);
        card.setStyle(RequestsUIStyle.cardStyle());

        VBox root = new VBox(card);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));
        root.setStyle(RequestsUIStyle.pageStyle());

        stage.setTitle("Track Requests");

        Scene scene = new Scene(root, 1100, 800);

        stage.setScene(scene);
        stage.show();

        loadRequests();
    }

    private void loadRequests() {

        try {

            ObservableList<RequestRecord> requests =
                    FXCollections.observableArrayList(
                            facade.getAllCustomerRequests()
                    );

            table.setItems(requests);

            messageLabel.setText(
                    requests.isEmpty()
                            ? "No requests found."
                            : requests.size() + " request(s) found."
            );

            messageLabel.setStyle(
                    "-fx-text-fill: #64748B;"
            );

        } catch (Exception ex) {

            messageLabel.setText(
                    "Could not load requests: " + ex.getMessage()
            );

            messageLabel.setStyle(
                    "-fx-text-fill: #C0392B;"
            );
        }
    }
}