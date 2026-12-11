package GUI;

import Database.DatabaseConnection;
import Users.AuthService;
import javafx.application.Application;

public class Launcher {
    public static void main(String[] args) {
       // DatabaseConnection.getInstance().initializeDatabase();
        AuthService authService=new AuthService();
        authService.seedAdmin();
        Application.launch(Login.class, args);
    }
}

/*
*
* email:     admin@gmail.com
* password : Admin@123
*
* */