package com.resuming.svara.dto;

import java.util.List;

public class SyncContactsResponse {
    private List<UserProfileResponse> registeredUsers;

    public SyncContactsResponse() {
    }

    public SyncContactsResponse(List<UserProfileResponse> registeredUsers) {
        this.registeredUsers = registeredUsers;
    }

    public List<UserProfileResponse> getRegisteredUsers() {
        return registeredUsers;
    }

    public void setRegisteredUsers(List<UserProfileResponse> registeredUsers) {
        this.registeredUsers = registeredUsers;
    }
}
