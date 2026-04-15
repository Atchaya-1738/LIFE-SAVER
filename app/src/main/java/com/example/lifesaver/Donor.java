package com.example.lifesaver;

public class Donor {
    private String name;
    private String email;
    private String phone;
    private String gender;
    private String bloodType;
    private String location;
    private String lastDonation;

    // Empty constructor required by Firestore
    public Donor() {}

    // Optional convenience constructor
    public Donor(String name, String email, String phone, String gender,
                 String bloodType, String location, String lastDonation) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.gender = gender;
        this.bloodType = bloodType;
        this.location = location;
        this.lastDonation = lastDonation;
    }

    // Getters and setters (Firestore uses the no-arg constructor + getters/setters)
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getBloodType() { return bloodType; }
    public void setBloodType(String bloodType) { this.bloodType = bloodType; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getLastDonation() { return lastDonation; }
    public void setLastDonation(String lastDonation) { this.lastDonation = lastDonation; }
}
