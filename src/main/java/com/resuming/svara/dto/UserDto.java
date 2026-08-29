package com.resuming.svara.dto;

public class UserDto {
    private String message;
    private boolean status;

    public UserDto() {
    }

    public UserDto(String message, boolean status) {
        this.message = message;
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }
}

