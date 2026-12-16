
package Addresses;

public class Address {

    private int id;
    private int userId;

    private String label;

    private String country;
    private String city;
    private String area;
    private String street;

    private String building;
    private String apartment;
    private String postalCode;
    private boolean isDefault;

    public Address(int id, int userId, String label, String country, String city,
                   String area, String street, String building, String apartment,
                   String postalCode, boolean isDefault){
        this.id = id;
        this.userId = userId;
        this.label = label;
        this.country = country;
        this.city = city;
        this.area = area;
        this.street = street;
        this.building = building;
        this.apartment = apartment;
        this.postalCode = postalCode;
        this.isDefault = isDefault;
    }

    public Address(int userId, String label, String country, String city, String area, String street, String building, String apartment, String postalCode) {        this.id=0;
        this.userId = userId;
        this.label = label;
        this.country = country;
        this.city = city;
        this.area = area;
        this.street = street;
        this.building = building;
        this.apartment = apartment;
        this.postalCode = postalCode;
        this.isDefault=false;
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }

    public String getLabel() { return label; }

    public String getCountry() { return country; }
    public String getCity() { return city; }
    public String getArea() { return area; }
    public String getStreet() { return street; }

    public String getBuilding() { return building; }
    public String getApartment() { return apartment; }
    public String getPostalCode() { return postalCode; }

    public boolean isDefault() { return isDefault; }

    public void setId(int id) { this.id = id; }

    public void setDefault(boolean isDefault) {
        this.isDefault = isDefault;
    }

    public String getFullAddress() {
        StringBuilder sb = new StringBuilder();

        if (building != null && !building.isBlank()) sb.append("Building ").append(building).append(", ");
        if (apartment != null && !apartment.isBlank()) sb.append("Apt ").append(apartment).append(", ");

        sb.append(street).append(", ")
                .append(area).append(", ")
                .append(city).append(", ")
                .append(country);

        if (postalCode != null && !postalCode.isBlank()) sb.append(" - ").append(postalCode);

        return sb.toString();
    }

    @Override
    public String toString() {
        return label + (isDefault ? "  (Default)" : "")
                + "\n" + getFullAddress();
    }
}
