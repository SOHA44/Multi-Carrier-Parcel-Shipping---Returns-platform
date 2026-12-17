
package GUI;

import ReturnsClaims.RequestRecord;
import ReturnsClaims.RequestsFacade;
import Users.Session;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MerchantClaimsPage {

    private final Stage stage;
    private final Runnable backAction;
    private final RequestsFacade facade;

    private TableView<RequestRecord> table;
    private ObservableList<RequestRecord> claimsList;

    public MerchantClaimsPage(Stage stage, Runnable backAction) {
        this.stage = stage;
        this.backAction = backAction;
        this.facade = new RequestsFacade();
    }

    public void show() {

        Label title = new Label("Manage Claim Requests");
        RequestsUIStyle.styleTitle(title);

        Label subtitle = new Label("Review and manage customer claims");
        RequestsUIStyle.styleSubtitle(subtitle);

        table = new TableView<>();
        claimsList = FXCollections.observableArrayList();

        TableColumn<RequestRecord, Number> idColumn = new TableColumn<>("Claim ID");
        idColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(
                        data.getValue().getRequestId())
        );

        TableColumn<RequestRecord, String> trackingColumn = new TableColumn<>("Tracking Number");
        trackingColumn.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getTrackingNumber())
        );

        TableColumn<RequestRecord, String> emailColumn =
                new TableColumn<>("Customer Email");
        emailColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getCustomerEmail())
        );

        TableColumn<RequestRecord, String> detailsColumn = new TableColumn<>("Problem Details");
        detailsColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getDetails())
        );
        detailsColumn.setPrefWidth(250);

        TableColumn<RequestRecord, String> statusColumn = new TableColumn<>("Status");
        statusColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getStatus()
                )
        );

        TableColumn<RequestRecord, String> dateColumn = new TableColumn<>("Created At");
        dateColumn.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getCreatedAt()
                )
        );

        TableColumn<RequestRecord, RequestRecord> actionsColumn = new TableColumn<>("Actions");

        actionsColumn.setCellValueFactory(
                data -> new javafx.beans.property.SimpleObjectProperty<>(
                        data.getValue()
                )
        );

        actionsColumn.setCellFactory(column -> new TableCell<>() {

            private final Button acceptButton = new Button("Accept");
            private final Button rejectButton = new Button("Reject");
            private final HBox buttons =
                    new HBox(8, acceptButton, rejectButton);

            {
                buttons.setAlignment(Pos.CENTER);

                acceptButton.setOnAction(event -> {
                    RequestRecord claim = getTableRow().getItem();

                    if (claim != null) {
                        updateClaimStatus(claim, "Accepted");
                    }
                });

                rejectButton.setOnAction(event -> {
                    RequestRecord claim = getTableRow().getItem();

                    if (claim != null) {
                        updateClaimStatus(claim, "Rejected");
                    }
                });
            }

            @Override
            protected void updateItem(RequestRecord claim, boolean empty) {
                super.updateItem(claim, empty);

                if (empty || claim == null)
                {
                    setGraphic(null);
                } else
                {
                    boolean pending = "Pending".equalsIgnoreCase(claim.getStatus());
                    acceptButton.setDisable(!pending);
                    rejectButton.setDisable(!pending);
                    setGraphic(buttons);
                }
            }
        });

        table.getColumns().addAll(idColumn, trackingColumn, emailColumn, detailsColumn, statusColumn, dateColumn, actionsColumn);

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        Button refreshButton = new Button("Refresh");
        RequestsUIStyle.stylePrimaryButton(refreshButton);
        refreshButton.setOnAction(event -> loadClaims());

        Button backButton = new Button("Back");
        RequestsUIStyle.styleSecondaryButton(backButton);
        backButton.setOnAction(event -> backAction.run());

        HBox buttonsBox = new HBox(10, refreshButton, backButton);
        buttonsBox.setAlignment(Pos.CENTER);

        VBox root = new VBox(
                15,
                title,
                subtitle,
                table,
                buttonsBox
        );

        root.setPadding(new Insets(25));
        root.setAlignment(Pos.CENTER);
        root.setStyle(RequestsUIStyle.pageStyle());

        loadClaims();

        Scene scene = new Scene(root, 1100, 650);
        stage.setScene(scene);
        stage.setTitle("Merchant - Claim Requests");
        stage.show();
    }

    private void loadClaims() {

        int merchantId = Session.get().getId();

        try {
            claimsList.setAll(
                    facade.getMerchantClaims(merchantId)
            );

            table.setItems(claimsList);

        } catch (java.sql.SQLException e) {
            e.printStackTrace();
        }
    }

    private void updateClaimStatus(
            RequestRecord claim,
            String status
    ) {

        int merchantId = Session.get().getId();

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirm Action");
        confirmation.setHeaderText(null);
        confirmation.setContentText(
                "Are you sure you want to " + status.toLowerCase()
                        + " this claim?"
        );

        confirmation.showAndWait().ifPresent(response -> {

            if (response == ButtonType.OK) {

                boolean updated = facade.updateClaimStatus(
                        claim.getRequestId(),
                        merchantId,
                        status
                );

                if (updated) {

                    showAlert(
                            Alert.AlertType.INFORMATION,
                            "Success",
                            "Claim has been " + status.toLowerCase()
                    );

                    loadClaims();

                } else {

                    showAlert(
                            Alert.AlertType.ERROR,
                            "Error",
                            "Unable to update this claim."
                    );
                }
            }
        });
    }

    private void showAlert(
            Alert.AlertType type,
            String title,
            String message
    ) {

        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
