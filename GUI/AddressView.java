
package GUI;

import Addresses.Address;
import Addresses.AddressService;
import Users.Session;
import Users.User;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;

import static Users.UserRole.*;

public class AddressView {

    @FXML
    private ListView<Address> addressesList;

    @FXML
    private TextField labelField;
    @FXML
    private TextField countryField;
    @FXML
    private TextField cityField;
    @FXML
    private TextField areaField;
    @FXML
    private TextField streetField;

    @FXML
    private TextField buildingField;
    @FXML
    private TextField apartmentField;
    @FXML
    private TextField postalCodeField;

    @FXML
    private Label messageLabel;
    @FXML
    private Button saveButton;

    private final AddressService addressService = new AddressService();

    private User currentUser;
    private Address selectedAddress;

    public void setUser(User user) {
        this.currentUser = user;
        loadAddresses();
    }

    @FXML
    public void initialize() {

        addressesList.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                fillForm(newValue);
            }
        });
    }

    private void loadAddresses() {
        addressesList.setItems(FXCollections.observableArrayList(addressService.getUserAddresses(currentUser)));
    }

    private void fillForm(Address address) {

        selectedAddress = address;
        labelField.setText(address.getLabel());
        countryField.setText(address.getCountry());
        cityField.setText(address.getCity());
        areaField.setText(address.getArea());
        streetField.setText(address.getStreet());
        buildingField.setText(address.getBuilding());
        apartmentField.setText(address.getApartment());
        postalCodeField.setText(address.getPostalCode());
        saveButton.setText("Update Address");
        messageLabel.setText("");
    }

    @FXML
    private void onSaveAddress() {

        Address address = new Address(
                currentUser.getId(),
                labelField.getText().trim(),
                countryField.getText().trim(),
                cityField.getText().trim(),
                areaField.getText().trim(),
                streetField.getText().trim(),
                buildingField.getText().trim(),
                apartmentField.getText().trim(),
                postalCodeField.getText().trim()
        );

        String result;

        if (selectedAddress == null) {

            result = addressService.saveAddress(currentUser, address);

        } else {

            address = new Address(
                    selectedAddress.getId(),
                    currentUser.getId(),
                    address.getLabel(),
                    address.getCountry(),
                    address.getCity(),
                    address.getArea(),
                    address.getStreet(),
                    address.getBuilding(),
                    address.getApartment(),
                    address.getPostalCode(),
                    selectedAddress.isDefault()
            );

            result = addressService.updateAddress(currentUser, address);
        }

        messageLabel.setText(result);

        if (result.contains("successfully")) {
            onClearForm();
            loadAddresses();
        }
    }

    @FXML
    private void onDeleteAddress() {

        if (selectedAddress == null) {
            messageLabel.setText("Please select an address first.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Address");
        alert.setHeaderText("Delete " + selectedAddress.getLabel() + "?");
        alert.setContentText("Are you sure you want to delete this address?");

        if (alert.showAndWait().orElse(ButtonType.CANCEL)
                == ButtonType.OK) {

            String result = addressService.deleteAddress(
                    currentUser,
                    selectedAddress.getId()
            );

            messageLabel.setText(result);

            onClearForm();
            loadAddresses();
        }
    }

    @FXML
    private void onSetDefault() {

        if (selectedAddress == null) {
            messageLabel.setText("Please select an address first.");
            return;
        }

        String result = addressService.setDefaultAddress(currentUser, selectedAddress.getId());

        messageLabel.setText(result);

        onClearForm();
        loadAddresses();
    }

    @FXML
    private void onClearForm() {

        selectedAddress = null;
        labelField.clear();
        countryField.clear();
        cityField.clear();
        areaField.clear();
        streetField.clear();
        buildingField.clear();
        apartmentField.clear();
        postalCodeField.clear();
        addressesList.getSelectionModel().clearSelection();
        saveButton.setText("Add Address");
    }


    public static void show(Stage stage) throws IOException {

        FXMLLoader loader = new FXMLLoader(AddressView.class.getResource("/Resources/AddressView.fxml"));
        Parent root = loader.load();
        AddressView controller = loader.getController();
        controller.setUser(Session.get());
        Scene scene = new Scene(root, 1100, 800);
        stage.setTitle("My Addresses");
        stage.setScene(scene);
        stage.show();
    }
    @FXML
    private void onBack(ActionEvent e) {
        Stage stage = (Stage) ((Node) e.getSource()).getScene().getWindow();
        switch (currentUser.getRole()) {
            case MERCHANT -> new MerchantDashboard().show(stage);
            case CUSTOMER -> new CustomerDashboard().show(stage);
        }

    }
}