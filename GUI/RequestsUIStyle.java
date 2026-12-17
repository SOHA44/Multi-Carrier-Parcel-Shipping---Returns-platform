package GUI;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextArea;
import javafx.scene.control.ComboBox;

public class RequestsUIStyle {

    public static final String BACKGROUND = "#F3F7FA";
    public static final String PRIMARY = "#2867B2";
    public static final String NAVY = "#263B55";
    public static final String MUTED = "#64748B";
    public static final String BORDER = "#D5DFEA";

    public static void styleTitle(Label label) {
        label.setStyle(
                "-fx-font-size: 24px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + NAVY + ";"
        );
    }

    public static void styleSubtitle(Label label) {
        label.setStyle(
                "-fx-font-size: 13px;" +
                        "-fx-text-fill: " + MUTED + ";"
        );
    }

    public static void stylePrimaryButton(Button button) {
        button.setPrefHeight(40);
        button.setStyle("-fx-background-color: " + PRIMARY + ";" +
        "-fx-text-fill: white;" + "-fx-font-weight: bold;" + "-fx-background-radius: 8;");
    }

    public static void styleSecondaryButton(Button button) {
        button.setPrefHeight(40);
        button.setStyle("-fx-background-color: white;" + "-fx-text-fill: " + NAVY + ";" +
        "-fx-border-color: " + BORDER + ";" + "-fx-border-radius: 8;" + "-fx-background-radius: 8;");
    }

    public static void styleInput(TextField field) {
        field.setPrefHeight(40);
        field.setStyle("-fx-background-color: white;" + "-fx-border-color: " + BORDER + ";" +
       "-fx-border-radius: 7;" + "-fx-background-radius: 7;" + "-fx-padding: 8;");
    }

    public static void styleInput(TextArea area) {
        area.setStyle("-fx-background-color: white;" + "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 7;" +
                        "-fx-background-radius: 7;"
        );
    }

    public static void styleInput(ComboBox<?> combo) {
        combo.setPrefHeight(40);
        combo.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 7;" +
                        "-fx-background-radius: 7;"
        );
    }

    public static String pageStyle() {
        return "-fx-background-color: " + BACKGROUND + ";";
    }

    public static String cardStyle() {
        return "-fx-background-color: white;" +
                "-fx-background-radius: 12;" +
                "-fx-border-radius: 12;" +
                "-fx-border-color: #E3EAF1;" +
                "-fx-padding: 25;";
    }
}
