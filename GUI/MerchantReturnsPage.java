package GUI;

import ReturnsClaims.RequestsFacade;
import ReturnsClaims.RequestRecord;
import Users.Session;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MerchantReturnsPage {

    private final Stage stage;
    private final Runnable backAction;
    private final RequestsFacade facade;

    private TableView<RequestRecord> table;
    private Label messageLabel;

    public MerchantReturnsPage(
            Stage stage,
            Runnable backAction
    ) {
        this.stage = stage;
        this.backAction = backAction;
        this.facade = new RequestsFacade();
    }

    public void show() {

        Label title = new Label("Return Requests");
        RequestsUIStyle.styleTitle(title);

        Label subtitle = new Label("Review and manage customer return requests.");
        RequestsUIStyle.styleSubtitle(subtitle);

        table = new TableView<>();
        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );
        table.setPrefHeight(400);

        TableColumn<RequestRecord, Integer> idColumn = new TableColumn<>("Return ID");

        idColumn.setCellValueFactory(new PropertyValueFactory<>("requestId"));

        TableColumn<RequestRecord, String> trackingColumn = new TableColumn<>("Shipment Tracking Number");

        trackingColumn.setCellValueFactory(new PropertyValueFactory<>("trackingNumber"));

        TableColumn<RequestRecord, String> emailColumn = new TableColumn<>("Customer Email");

        emailColumn.setCellValueFactory(new PropertyValueFactory<>("customerEmail"));

        TableColumn<RequestRecord, String> detailsColumn = new TableColumn<>("Return Reason");

        detailsColumn.setCellValueFactory(new PropertyValueFactory<>("details"));

        TableColumn<RequestRecord, String> statusColumn = new TableColumn<>("Status");

        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        TableColumn<RequestRecord, String> dateColumn = new TableColumn<>("Created At");

        dateColumn.setCellValueFactory(new PropertyValueFactory<>("createdAt"));

        TableColumn<RequestRecord, Void> actionColumn = new TableColumn<>("Actions");

        actionColumn.setCellFactory(column -> new TableCell<>() {

                    private final Button accept = new Button("Accept");

                    private final Button reject = new Button("Reject");

                    private final HBox buttons = new HBox(8, accept, reject);

                    {
                        RequestsUIStyle.stylePrimaryButton(accept);
                        RequestsUIStyle.styleSecondaryButton(reject);

                        accept.setStyle(
                                "-fx-background-color: #218838;" +
                                        "-fx-text-fill: white;" +
                                        "-fx-background-radius: 8;"
                        );

                        reject.setStyle(
                                "-fx-background-color: #C0392B;" +
                                        "-fx-text-fill: white;" +
                                        "-fx-background-radius: 8;"
                        );

                        buttons.setAlignment(Pos.CENTER);

                        accept.setOnAction(e ->
                                updateStatus(getTableView().getItems().get(getIndex()),
                                        "Accepted")
                        );

                        reject.setOnAction(e ->
                                updateStatus(getTableView().getItems().get(getIndex()),
                                        "Rejected")
                        );
                    }

                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);

                        if (empty || getIndex() >= getTableView().getItems().size()) {
                            setGraphic(null);
                            return;
                        }

                        RequestRecord request =
                                getTableView().getItems().get(getIndex());

                        boolean pending =
                                "Pending".equalsIgnoreCase(request.getStatus());

                        accept.setDisable(!pending);
                        reject.setDisable(!pending);

                        setGraphic(buttons);
                    }
                });

        table.getColumns().addAll(
                idColumn,
                trackingColumn,
                emailColumn,
                detailsColumn,
                statusColumn,
                dateColumn,
                actionColumn
        );

        Button refreshButton = new Button("Refresh");
        RequestsUIStyle.stylePrimaryButton(refreshButton);

        Button backButton = new Button("Back");
        RequestsUIStyle.styleSecondaryButton(backButton);

        messageLabel = new Label();

        refreshButton.setOnAction(e -> loadRequests());
        backButton.setOnAction(e -> backAction.run());

        VBox card = new VBox(
                15,
                title,
                subtitle,
                table,
                messageLabel,
                new HBox(10, refreshButton, backButton)
        );

        card.setAlignment(Pos.CENTER_LEFT);
        card.setMaxWidth(1050);
        card.setStyle(RequestsUIStyle.cardStyle());

        VBox root = new VBox(card);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));
        root.setStyle(RequestsUIStyle.pageStyle());

        stage.setTitle("Merchant - Return Requests");
        stage.setScene(new Scene(root, 1100, 800));
        stage.show();

        loadRequests();
    }

    private void loadRequests() {
        try {
            int merchantId = Session.get().getId();

            table.setItems(
                    FXCollections.observableArrayList(
                            facade.getMerchantReturns(merchantId)
                    )
            );

            messageLabel.setText(
                    table.getItems().size() + " return request(s) found."
            );

        } catch (Exception ex) {
            messageLabel.setText(
                    "Could not load requests: " + ex.getMessage()
            );
        }
    }

    private void updateStatus(
            RequestRecord request,
            String status
    ) {
        try {
            int merchantId = Session.get().getId();

            boolean updated = facade.updateReturnStatus(
                    request.getRequestId(),
                    merchantId,
                    status
            );

            if (updated) {
                messageLabel.setText(
                        "Request #" + request.getRequestId() +
                                " has been " + status + "."
                );
            } else {
                messageLabel.setText(
                        "Could not update request. It may have already been processed."
                );
            }

            loadRequests();

        } catch (Exception ex) {
            messageLabel.setText(
                    "Error updating request: " + ex.getMessage()
            );
        }
    }
}
