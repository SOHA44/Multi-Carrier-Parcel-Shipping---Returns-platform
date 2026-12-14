package GUI;

import Users.AuthService;
import Users.Session;
import Users.User;
import Users.UserRole;

import javafx.application.Application;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import javafx.scene.control.Label;
import javafx.event.ActionEvent;
import java.io.IOException;
import java.util.Objects;

public class Login extends Application {

    private final AuthService authService = new AuthService();
    private static Stage primaryStage;
    @FXML
    private TextField email;
    @FXML
    Label ErrorLabel;
    @FXML
    private PasswordField password;

    @Override
    public void start(Stage stage) throws IOException {


        Parent root= FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/Resources/Login.fxml")));
        Scene scene = new Scene(root, 1100, 800);
        stage.setTitle("Login");
        stage.setScene(scene);
        stage.show();
    }

    public void onLogin(ActionEvent e) {
        User user = authService.login(email.getText().trim(), password.getText().trim());
        primaryStage=(Stage) ((Node) e.getSource()).getScene().getWindow();
            if (user == null) {
                ErrorLabel.setText("Invalid email or password.");
                return;
            }
            Session.set(user);
            switch (user.getRole()) {
                case MERCHANT       -> new ShippingApp().showShippingScreen(primaryStage);
                case DISPATCH_STAFF -> new DispatchDashboard().show(primaryStage);
                case CUSTOMER       -> new CustomerDashboard().show(primaryStage);
                case ADMIN          -> new AdminDashboard().show(primaryStage);
            }

    }

    public void onRegister(ActionEvent e) throws IOException {
        primaryStage=(Stage) ((Node) e.getSource()).getScene().getWindow();
        new Register().start(primaryStage);

    }
}
