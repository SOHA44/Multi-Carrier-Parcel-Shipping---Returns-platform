package GUI;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

/** Reusable JavaFX controls and styles used by ShippingApp. */
public final class UIHelper {

    private static final String BLUE = "#527DAA";
    private static final String DARK = "#263B55";

    private UIHelper() {
        // Utility class; do not instantiate.
    }

    public static javafx.scene.control.TextField createTextField(String prompt) {
        javafx.scene.control.TextField field = new javafx.scene.control.TextField();
        field.setPromptText(prompt);
        styleInput(field);
        field.setMaxWidth(Double.MAX_VALUE);
        return field;
    }

    public static <T> ComboBox<T> createComboBox() {
        ComboBox<T> combo = new ComboBox<>();
        combo.setMaxWidth(Double.MAX_VALUE);
        styleInput(combo);
        return combo;
    }

    public static CheckBox createCheckBox(String text) {
        CheckBox checkBox = new CheckBox(text);
        checkBox.setStyle("-fx-font-size: 13px; -fx-text-fill: #333333;");
        return checkBox;
    }

    public static Button createButton(String text) {
        Button button = new Button(text);
        button.setStyle(
                "-fx-background-color: " + BLUE + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 10 18;" +
                        "-fx-background-radius: 8;" +
                        "-fx-cursor: hand;"
        );
        return button;
    }

    public static Button createSecondaryButton(String text) {
        Button button = new Button(text);
        button.setStyle(
                "-fx-background-color: #E8EFF7;" +
                        "-fx-text-fill: " + DARK + ";" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 10 18;" +
                        "-fx-background-radius: 8;" +
                        "-fx-cursor: hand;"
        );
        return button;
    }

    public static Label createLabel(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-font-size: 13px; -fx-text-fill: #344054;");
        return label;
    }

    public static Label createTitle(String text) {
        Label label = new Label(text);
        label.setStyle(
                "-fx-font-size: 19px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + DARK + ";"
        );
        return label;
    }

    public static Label createSectionTitle(String text) {
        Label label = new Label(text);
        label.setStyle(
                "-fx-font-size: 17px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + DARK + ";"
        );
        return label;
    }

    public static VBox createVBox(double spacing) {
        VBox box = new VBox(spacing);
        box.setPadding(new Insets(16));
        return box;
    }

    public static HBox createHBox(double spacing) {
        HBox box = new HBox(spacing);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    public static void styleInput(Control control) {
        control.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #D9E2EF;" +
                        "-fx-border-radius: 7;" +
                        "-fx-background-radius: 7;" +
                        "-fx-padding: 8;"
        );
    }

    public static void styleCard(Pane pane) {
        pane.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: #E1E8F0;" +
                        "-fx-border-radius: 12;"
        );
    }
}
