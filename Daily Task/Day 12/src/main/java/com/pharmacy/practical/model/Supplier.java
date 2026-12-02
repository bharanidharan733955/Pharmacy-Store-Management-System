package com.pharmacy.practical.model;

/**
 * Represents a pharmaceutical supplier for stock purchase intake.
 */
public class Supplier extends BaseEntity {

    private static int counter = 0;

    private String companyName;
    private String contactPerson;
    private String phone;

    public Supplier(String companyName) {
        this(companyName, "Operations Desk", "N/A");
    }

    public Supplier(String companyName, String contactPerson, String phone) {
        this(null, companyName, contactPerson, phone);
    }

    public Supplier(String id, String companyName, String contactPerson, String phone) {
        super(resolveId(id));
        setCompanyName(companyName);
        setContactPerson(contactPerson);
        setPhone(phone);
    }

    private static String resolveId(String id) {
        counter++;
        if (id != null && !id.trim().isEmpty()) {
            return id.trim();
        }
        return String.format("S%03d", 100 + counter);
    }

    public static void resetCounter() {
        counter = 0;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        if (companyName == null || companyName.trim().isEmpty()) {
            throw new IllegalArgumentException("Supplier company name must not be blank.");
        }
        this.companyName = companyName.trim();
    }

    public String getContactPerson() {
        return contactPerson;
    }

    public void setContactPerson(String contactPerson) {
        if (contactPerson == null || contactPerson.trim().isEmpty()) {
            throw new IllegalArgumentException("Contact person must not be blank.");
        }
        this.contactPerson = contactPerson.trim();
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            throw new IllegalArgumentException("Supplier phone must not be blank.");
        }
        this.phone = phone.trim();
    }

    @Override
    public String toString() {
        return String.format("[%s] %-22s | Contact: %-16s | Phone: %s",
                getId(), companyName, contactPerson, phone);
    }
}

