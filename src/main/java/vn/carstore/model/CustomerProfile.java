package vn.carstore.model;

public record CustomerProfile(String fullName, String phone, String email, String address) {
    public String getFullName() { return fullName; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getAddress() { return address; }
}
