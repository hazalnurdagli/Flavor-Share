package com.flavorshare.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public class ProfileUpdateForm {

    @Size(max = 80, message = "Display name must be 80 characters or fewer.")
    private String displayName;

    @Email(message = "Enter a valid email address.")
    @Size(max = 120, message = "Email must be 120 characters or fewer.")
    private String email;

    @Size(max = 500, message = "Bio must be 500 characters or fewer.")
    private String bio;

    @Size(min = 6, max = 100, message = "Password must be between 6 and 100 characters.")
    private String newPassword;

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }
}
