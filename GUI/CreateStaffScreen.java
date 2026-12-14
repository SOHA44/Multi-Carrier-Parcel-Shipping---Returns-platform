package GUI;

import Users.AuthService;
import Users.PermissionService;
import Users.Session;
import Users.UserPermission;
import Users.UserRole;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class CreateStaffScreen {

    private static final String SUCCESS = "Registration successful!";

    private final AuthService authService = new AuthService();

    private final TextField nameField = new TextField();
    private final TextField emailField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final PasswordField confirmField = new PasswordField();
    private final ComboBox<UserRole> roleBox = new ComboBox<>();
    private final Label messageLabel = new Label();

    public void show(Stage stage) {

        if (!PermissionService.can(Session.get(), UserPermission.MANAGE_USERS)) {
            new Alert(Alert.AlertType.WARNING, "You are not allowed to create staff accounts").showAndWait();
            return;
        }

        Label title = new Label("Create Staff Account");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        nameField.setPromptText("Full name");
        emailField.setPromptText("Email");
        passwordField.setPromptText("At least 8 characters");
        confirmField.setPromptText("Repeat password");
        roleBox.getItems().addAll(UserRole.DISPATCH_STAFF, UserRole.ADMIN);
        roleBox.setValue(UserRole.DISPATCH_STAFF);
        roleBox.setMaxWidth(Double.MAX_VALUE);

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        ColumnConstraints labels = new ColumnConstraints();
        ColumnConstraints fields = new ColumnConstraints();
        fields.setHgrow(Priority.ALWAYS);
        form.getColumnConstraints().addAll(labels, fields);

        int r = 0;
        form.addRow(r++, new Label("Full name"), nameField);
        form.addRow(r++, new Label("Email"), emailField);
        form.addRow(r++, new Label("Password"), passwordField);
        form.addRow(r++, new Label("Confirm password"), confirmField);
        form.addRow(r++, new Label("Role"), roleBox);

        messageLabel.setWrapText(true);

        Button createBtn = new Button("Create account");
        createBtn.setDefaultButton(true);
        createBtn.setOnAction(e -> create());
        Button backBtn = new Button("Back");
        backBtn.setOnAction(e -> new AdminDashboard().show(stage));

        VBox box = new VBox(14, title, form, messageLabel, new HBox(10, createBtn, backBtn));
        box.setPadding(new Insets(30));
        box.setMaxWidth(480);

        VBox root = new VBox(box);
        root.setAlignment(Pos.CENTER);

        stage.setTitle("Create Staff Account");
        stage.setScene(new Scene(root, 1100, 800));
        stage.show();
    }

    private void create() {
        if (!passwordField.getText().equals(confirmField.getText())) {
            showError("Passwords do not match");
            return;
        }

        String result = authService.createStaff(Session.get(), nameField.getText(),
                emailField.getText(), passwordField.getText(), roleBox.getValue());

        if (result.equals(SUCCESS)) {
            showOk("Account created for " + emailField.getText().trim().toLowerCase());
            nameField.clear();
            emailField.clear();
            passwordField.clear();
            confirmField.clear();
        } else {
            showError(result);
        }
    }

    private void showError(String text) {
        messageLabel.setStyle("-fx-text-fill: #c62828;");
        messageLabel.setText(text);
    }

    private void showOk(String text) {
        messageLabel.setStyle("-fx-text-fill: #2e7d32;");
        messageLabel.setText(text);
    }
}