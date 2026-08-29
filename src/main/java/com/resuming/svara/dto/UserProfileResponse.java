package com.resuming.svara.dto;

public class UserProfileResponse {
    private String id;
    private String phone;
    private String profilePicture;

    public UserProfileResponse() {
    }

    public UserProfileResponse(String id, String phone, String profilePicture) {
        this.id = id;
        this.phone = phone;
        this.profilePicture = profilePicture;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getProfilePicture() {
        return profilePicture;
    }

    public void setProfilePicture(String profilePicture) {
        this.profilePicture = profilePicture;
    }
}
