package GUI;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MerchantRequestsDashboard {

    private final Stage stage;
    private final Runnable backAction;

    public MerchantRequestsDashboard(Stage stage) {

        this.stage = stage;

        this.backAction = () -> {
            new MerchantDashboard().show(stage);
        };
    }

    public void show() {

        Label title = new Label("Merchant Requests");

        title.setStyle(
                "-fx-font-size: 25px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #263B55;"
        );

        Label subtitle = new Label(
                "Manage customer return requests and claims"
        );

        subtitle.setStyle(
                "-fx-font-size: 13px;" +
                        "-fx-text-fill: #64748B;"
        );

        Button returnButton = createButton("View Return Requests", true);

        Button claimButton = createButton("View Claims", true);

        Button backButton = createButton("Back", false);

        returnButton.setOnAction(e -> new MerchantReturnsPage(stage, this::show).show());

        claimButton.setOnAction(e -> new MerchantClaimsPage(stage, this::show).show());

        backButton.setOnAction(e -> backAction.run());

        VBox root = new VBox(
                15,
                title,
                subtitle,
                returnButton,
                claimButton,
                backButton
        );

        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(35));
        root.setStyle("-fx-background-color: #F3F7FA;");

        Scene scene = new Scene(root, 1100, 800);

        stage.setTitle("Merchant Requests");
        stage.setScene(scene);
        stage.show();
    }

    private Button createButton(String text, boolean primary) {

        Button button = new Button(text);

        button.setPrefWidth(260);
        button.setPrefHeight(42);

        if (primary) {
            RequestsUIStyle.stylePrimaryButton(button);
        } else {
            RequestsUIStyle.styleSecondaryButton(button);
        }

        return button;
    }
}
