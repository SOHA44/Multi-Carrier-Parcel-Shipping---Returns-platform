package GUI;

import ReturnsClaims.RequestsFacade;
import ReturnsClaims.ClaimService;

import Users.Session;
import Users.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class SubmitClaimPage {

    private final Stage stage;
    private final RequestsFacade facade;
    private final Runnable backAction;

    private TextField trackingNumberField;
    private ComboBox<String> problemTypeCombo;
    private TextArea descriptionArea;
    private Label messageLabel;

    public SubmitClaimPage(
            Stage stage,
            RequestsFacade facade,
            Runnable backAction
    ) {
        this.stage = stage;
        this.facade = facade;
        this.backAction = backAction;
    }

    public void show() {

        Label title = new Label("Submit Claim");
        RequestsUIStyle.styleTitle(title);

        Label subtitle = new Label(
                "Report a problem with your shipment."
        );
        RequestsUIStyle.styleSubtitle(subtitle);

        Label trackingLabel = new Label("Shipment Tracking Number");

        trackingNumberField = new TextField();
        trackingNumberField.setPromptText("Enter tracking number");
        RequestsUIStyle.styleInput(trackingNumberField);

        Label problemLabel = new Label("Problem Type");

        problemTypeCombo = new ComboBox<>();
        problemTypeCombo.getItems().addAll(
                "Damaged",
                "Lost",
                "Delayed",
                "Other"
        );
        problemTypeCombo.setPromptText("Select problem type");
        problemTypeCombo.setMaxWidth(Double.MAX_VALUE);
        RequestsUIStyle.styleInput(problemTypeCombo);

        Label descriptionLabel = new Label("Description");

        descriptionArea = new TextArea();
        descriptionArea.setPromptText("Describe the problem...");
        descriptionArea.setPrefRowCount(4);
        descriptionArea.setWrapText(true);
        RequestsUIStyle.styleInput(descriptionArea);

        Button submitButton = new Button("Submit Claim");
        RequestsUIStyle.stylePrimaryButton(submitButton);
        submitButton.setMaxWidth(Double.MAX_VALUE);

        Button backButton = new Button("Back");
        RequestsUIStyle.styleSecondaryButton(backButton);
        backButton.setMaxWidth(Double.MAX_VALUE);

        messageLabel = new Label();
        messageLabel.setWrapText(true);

        submitButton.setOnAction(e -> submitClaim());
        backButton.setOnAction(e -> backAction.run());

        VBox card = new VBox(
                12,
                title,
                subtitle,
                trackingLabel,
                trackingNumberField,
                problemLabel,
                problemTypeCombo,
                descriptionLabel,
                descriptionArea,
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

        stage.setTitle("Submit Claim");

        Scene scene = new Scene(root, 1100, 800);

        stage.setScene(scene);
        stage.show();
    }

    private void submitClaim() {

        try {

            String trackingNumber = trackingNumberField.getText().trim();

            String problemType = problemTypeCombo.getValue();

            String description = descriptionArea.getText().trim();

            User currentU = Session.get();
            int userid = currentU.getId();

            ClaimService claim = new ClaimService(trackingNumber, userid, problemType, description);

            String result = facade.submitClaim(claim);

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
                problemTypeCombo.getSelectionModel().clearSelection();
                descriptionArea.clear();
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