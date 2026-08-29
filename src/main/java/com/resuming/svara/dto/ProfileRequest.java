package com.resuming.svara.dto;

public class ProfileRequest {
    private String profilePicture;

    public ProfileRequest() {
    }

    public ProfileRequest(String profilePicture) {
        this.profilePicture = profilePicture;
    }

    public String getProfilePicture() {
        return profilePicture;
    }

    public void setProfilePicture(String profilePicture) {
        this.profilePicture = profilePicture;
    }
}
