package hr.java.fx.company.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Represents an address model with details like street, city, house number, and postal code.
 * <p>
 * This class extends the {@link Entity} class and implements {@link Serializable},
 * making it suitable for persistence and serialization operations.
 * </p>
 *
 * <p>
 * Each address has optional `id` support through the superclass {@link Entity}.
 * </p>
 *
 */
public class Address extends Entity implements Serializable {

    private String street;
    private String city;
    private String houseNumber;
    private String postalCode;

    public Address(String street, String city, String houseNumber, String postalCode) {
        this.street = street;
        this.city = city;
        this.houseNumber = houseNumber;
        this.postalCode = postalCode;
    }

    public Address(Long id, String street, String city, String houseNumber, String postalCode) {
        super(id);
        this.street = street;
        this.city = city;
        this.houseNumber = houseNumber;
        this.postalCode = postalCode;
    }

    public String getStreet() {
        return street;
    }

    public void setStreet(String street) {
        this.street = street;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getHouseNumber() {
        return houseNumber;
    }

    public void setHouseNumber(String houseNumber) {
        this.houseNumber = houseNumber;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Address address)) return false;
        if (!super.equals(o)) return false;
        return Objects.equals(street, address.street)
                && Objects.equals(city, address.city)
                && Objects.equals(houseNumber, address.houseNumber)
                && Objects.equals(postalCode, address.postalCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), street, city, houseNumber, postalCode);
    }
}
