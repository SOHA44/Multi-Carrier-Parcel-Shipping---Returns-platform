
package GUI;

import Users.AuthService;
import Users.User;
import Users.UserRole;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

import javafx.event.ActionEvent;
import java.io.IOException;
import java.util.Objects;


public class Register {

    private final AuthService authService = new AuthService();


    @FXML
    private TextField nameField;

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    public PasswordField confirmField;

    @FXML
    private ComboBox<UserRole> roleBox;

    @FXML
    private Label message;

    @FXML
    public void initialize() {
        roleBox.getItems().addAll(
                UserRole.CUSTOMER,
                UserRole.MERCHANT
        );

        roleBox.setValue(UserRole.CUSTOMER);
    }


    public void start(Stage stage) throws IOException {
        Parent root= FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/Resources/Register.fxml")));
        Scene scene = new Scene(root, 1100, 800);
        stage.setTitle("Register");
        stage.setScene(scene);
        stage.show();
    }


    @FXML
    private void onCreateAccount(ActionEvent e) throws IOException {


        if (nameField.getText().isBlank() || emailField.getText().isBlank() || passwordField.getText().isBlank() || roleBox.getValue() == null) {
            message.setText("Please fill in all fields");
            return;
        }

        if(!passwordField.getText().equals(confirmField.getText())){

            message.setText("Passwords do not match");
            return;


        }

        String result = authService.register(nameField.getText(), emailField.getText(), passwordField.getText(), roleBox.getValue());

        if (result.startsWith("Registration successful")) {

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Registration");
            alert.setHeaderText(null);
            alert.setContentText("Registration successful!");
            alert.showAndWait();

            Stage stage = (Stage) ((Node) e.getSource()).getScene().getWindow();
            new Login().start(stage);

        } else {
            message.setText(result);
        }
    }


    @FXML
    private void onLogin(ActionEvent e) throws IOException {
        Stage stage = (Stage) ((Node) e.getSource()).getScene().getWindow();

        new Login().start(stage);

    }
}
