package com.example.lifesaver;

public class BloodRequest {
    private String name, bloodGroup, phone, location, message;

    public BloodRequest() {} // Needed for Firebase

    public String getName() { return name; }
    public String getBloodGroup() { return bloodGroup; }
    public String getPhone() { return phone; }
    public String getLocation() { return location; }
    public String getMessage() { return message; }
}
