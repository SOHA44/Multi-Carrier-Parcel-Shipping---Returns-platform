
package GUI;

import ReturnsClaims.RequestsFacade;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class CustomerRequestsDashboard {

    private final Stage stage;
    private final RequestsFacade facade;
    private final Runnable backAction;

    public CustomerRequestsDashboard(Stage stage) {

        this.stage = stage;
        this.facade = new RequestsFacade();
        this.backAction = () -> {new CustomerDashboard().show(stage);};
    }
    public void show() {

        Label title = new Label("Returns & Claims");

        title.setStyle(
                "-fx-font-size: 25px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #263B55;"
        );

        Label subtitle = new Label(
                "Manage your return requests and claims"
        );

        subtitle.setStyle(
                "-fx-font-size: 13px;" +
                        "-fx-text-fill: #64748B;"
        );

        Button trackButton = createButton("Track Requests", true);
        Button returnButton = createButton("Submit Return", false);
        Button claimButton = createButton("Submit Claim", false);
        Button backButton = createButton("Back", false);

        trackButton.setOnAction(e -> new TrackRequestsPage(stage, facade, this::show).show());

        returnButton.setOnAction(e -> new SubmitReturnPage(stage, facade, this::show).show());

        claimButton.setOnAction(e -> new SubmitClaimPage(stage, facade, this::show).show());

        backButton.setOnAction(e -> backAction.run());

        VBox root = new VBox(15, title, subtitle, trackButton, returnButton, claimButton, backButton);

        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(35));
        root.setStyle("-fx-background-color: #F3F7FA;");

        Scene scene = new Scene(root, 1100, 800);

        stage.setTitle("Customer Requests");
        stage.setScene(scene);
        stage.show();

    }

    private Button createButton(String text, boolean primary) {

        Button button = new Button(text);

        button.setPrefWidth(260);
        button.setPrefHeight(42);

        if (primary) {
            RequestsUIStyle.stylePrimaryButton(button);
        }
        else {
            RequestsUIStyle.styleSecondaryButton(button);
        }

        return button;
    }
}
