package GUI;

import ReturnsClaims.RequestsFacade;
import ReturnsClaims.ReturnService;

import Users.Session;
import Users.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class SubmitReturnPage {

    private final Stage stage;
    private final RequestsFacade facade;
    private final Runnable backAction;

    private TextField trackingNumberField;
    private TextField reasonField;
    private Label messageLabel;

    public SubmitReturnPage(
            Stage stage,
            RequestsFacade facade,
            Runnable backAction
    ) {
        this.stage = stage;
        this.facade = facade;
        this.backAction = backAction;
    }

    public void show() {

        Label title = new Label("Submit Return");
        RequestsUIStyle.styleTitle(title);

        Label subtitle = new Label(
                "Enter shipment details to request a return."
        );
        RequestsUIStyle.styleSubtitle(subtitle);

        Label trackingLabel = new Label("Shipment Tracking Number");

        trackingNumberField = new TextField();
        trackingNumberField.setPromptText("Enter tracking number");
        RequestsUIStyle.styleInput(trackingNumberField);

        Label reasonLabel = new Label("Return Reason");

        reasonField = new TextField();
        reasonField.setPromptText(
                "Explain why you want to return this shipment..."
        );
        RequestsUIStyle.styleInput(reasonField);

        Button submitButton = new Button("Submit Return");
        RequestsUIStyle.stylePrimaryButton(submitButton);
        submitButton.setMaxWidth(Double.MAX_VALUE);

        Button backButton = new Button("Back");
        RequestsUIStyle.styleSecondaryButton(backButton);
        backButton.setMaxWidth(Double.MAX_VALUE);

        messageLabel = new Label();
        messageLabel.setWrapText(true);

        submitButton.setOnAction(e -> submitReturn());
        backButton.setOnAction(e -> backAction.run());

        VBox card = new VBox(
                12,
                title,
                subtitle,
                trackingLabel,
                trackingNumberField,
                reasonLabel,
                reasonField,
                submitButton,
                messageLabel,
                backButton
        );

        card.setAlignment(Pos.CENTER_LEFT);
        card.setMaxWidth(430);
        card.setStyle(RequestsUIStyle.cardStyle());

        VBox root = new VBox(card);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle(RequestsUIStyle.pageStyle());

        stage.setTitle("Submit Return");

        Scene scene = new Scene(root, 1100, 800);

        stage.setScene(scene);
        stage.show();
    }

    private void submitReturn() {

        try {

            String trackingNumber = trackingNumberField.getText().trim();

            String reason = reasonField.getText().trim();
             User currentU = Session.get();
             int userId= currentU.getId();

            ReturnService request = new ReturnService(trackingNumber,userId, reason);

            String result = facade.submitReturn(request);

            boolean success = false;
            if (result != null && result.startsWith("SUCCESS:")) {
                success = true;
            }
            String message = "An unexpected error occurred.";

            if (result != null) {
                message = result.substring(result.indexOf(":") + 1).trim();
            }

            showMessage(message, success);

            if (success) {
                trackingNumberField.clear();
                reasonField.clear();
            }

        } catch (Exception ex) {

            showMessage(
                    "Error: " + ex.getMessage(),
                    false
            );
        }
    }

    private void showMessage(
            String message,
            boolean success
    ) {

        messageLabel.setText(message);

        messageLabel.setStyle(
                "-fx-font-size: 12px;" +
                        "-fx-text-fill: " +
                        (success ? "#218838" : "#C0392B") + ";"
        );
    }
}