package GUI;

import Users.AuthService;
import Users.Session;
import Users.User;
import Users.UserRole;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class Profile {

    @FXML
    private TextField nameField;

    @FXML
    private TextField emailField;
    @FXML
    private PasswordField emailPasswordField;
    @FXML
    private PasswordField currentPasswordField;
    @FXML
    private PasswordField newPasswordField;
    @FXML
    private PasswordField confirmField;
    @FXML
    private Label message;

    private final AuthService authService = new AuthService();
    private User user;

    @FXML
    public void initialize() {
        user = Session.get();
        if (user == null) return;

        nameField.setText(user.getFullName());
        emailField.setText(user.getEmail());
    }


    public void start(Stage stage) throws IOException {
        Parent root= FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/Resources/Profile.fxml")));
        Scene scene = new Scene(root, 1100, 800);
        stage.setTitle("Profile");
        stage.setScene(scene);
        stage.show();
    }

    @FXML
    private void onUpdateName() {
        String result = authService.updateName(user, nameField.getText());
        showMessage(result, result.endsWith("successfully!"));
    }

    @FXML
    private void onUpdateEmail() {
        String result = authService.updateEmail(user, emailField.getText(), emailPasswordField.getText());

        boolean ok = result.endsWith("successfully!");
        showMessage(result, ok);
        if (ok) emailPasswordField.clear();
    }

    @FXML
    private void onUpdatePassword() {
        if (!newPasswordField.getText().equals(confirmField.getText())) {
            showMessage("Passwords do not match.", false);
            return;
        }

        String result = authService.updatePassword(user, currentPasswordField.getText(), newPasswordField.getText());

        boolean ok = result.endsWith("successfully!");
        showMessage(result, ok);
        if (ok) {
            currentPasswordField.clear();
            newPasswordField.clear();
            confirmField.clear();
        }
    }

    @FXML
    private void onBack(ActionEvent e) {
        Stage stage = (Stage) ((Node) e.getSource()).getScene().getWindow();
        switch (user.getRole()) {
            case MERCHANT       -> new MerchantDashboard().show(stage);
            case CUSTOMER       -> new CustomerDashboard().show(stage);
        }

    }

    private void showMessage(String text, boolean success) {
        message.setText(text);
        message.setStyle(success ? "-fx-text-fill: #2E7D32;" : "-fx-text-fill: #D32F2F;");
    }
}