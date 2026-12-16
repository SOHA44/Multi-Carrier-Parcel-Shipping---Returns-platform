package Addresses;

import Users.User;
import Users.UserRole;

import java.util.List;

public class AddressService {

    private final AddressDAO addressDAO = new AddressDAO();

    public List<Address> getUserAddresses(User user) {

        if (user == null) {
            throw new IllegalArgumentException("No user logged in.");
        }

        return addressDAO.getAddressesByUserId(user.getId());
    }

    public String saveAddress(User user, Address address) {

        String validation = validateAddress(user, address);

        if (!validation.equals("OK")) {
            return validation;
        }

        addressDAO.saveAddress(address);

        return "Address added successfully!";
    }

    public String updateAddress(User user, Address address) {

        if (user == null || address == null) {
            return "Invalid user or address.";
        }

        if (address.getUserId() != user.getId()) {
            return "You cannot modify this address.";
        }

        String validation = validateAddress(user, address);

        if (!validation.equals("OK")) {
            return validation;
        }

        addressDAO.updateAddress(address);

        return "Address updated successfully!";
    }

    public String deleteAddress(User user, int addressId) {

        if (user == null) {
            return "No user logged in.";
        }

        addressDAO.deleteAddress(addressId, user.getId());

        return "Address deleted successfully!";
    }

    public String setDefaultAddress(User user, int addressId) {

        if (user == null) {
            return "No user logged in.";
        }

        addressDAO.setDefaultAddress(addressId, user.getId());

        return "Default address updated!";
    }

    private String validateAddress(User user, Address address) {

        if (user == null || address == null) {
            return "Invalid user or address.";
        }

        if (address.getUserId() != user.getId()) {
            return "Invalid address owner.";
        }

        if (isEmpty(address.getLabel()) || isEmpty(address.getCountry())
                || isEmpty(address.getCity()) || isEmpty(address.getArea())
                || isEmpty(address.getStreet())) {
            return "Please fill in all required fields.";
        }


        return "OK";
    }

    private boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    public Address getDefaultAddress(int userid) {
        return addressDAO.getDefaultAddressByUserId(userid);

    }

}