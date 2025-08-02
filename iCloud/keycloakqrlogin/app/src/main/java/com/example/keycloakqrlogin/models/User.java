package com.example.keycloakqrlogin.models;

import com.google.gson.annotations.SerializedName;

public class User {
    @SerializedName(value = "preferred_username", alternate = {"username"})
    private String username;
    
    private String email;
    
    @SerializedName("given_name")
    private String firstName;
    
    @SerializedName("family_name")
    private String lastName;
    
    private String fullName;
    
    @SerializedName("name")
    private String keycloakFullName;

    public User() {}

    public User(String username, String email, String firstName, String lastName) {
        this.username = username;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.fullName = firstName + " " + lastName;
    }

    // Getters and Setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getFullName() { 
        if (fullName == null) {
            if (keycloakFullName != null) {
                return keycloakFullName;
            } else if (firstName != null && lastName != null) {
                return firstName + " " + lastName;
            } else if (firstName != null) {
                return firstName;
            } else if (lastName != null) {
                return lastName;
            } else {
                return username;
            }
        }
        return fullName; 
    }
    
    public void setFullName(String fullName) { this.fullName = fullName; }
    
    public String getKeycloakFullName() { return keycloakFullName; }
    public void setKeycloakFullName(String keycloakFullName) { this.keycloakFullName = keycloakFullName; }
}