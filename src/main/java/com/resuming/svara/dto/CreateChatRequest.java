package com.resuming.svara.dto;

public class CreateChatRequest {
    private String recipientPhone;

    public CreateChatRequest() {
    }

    public CreateChatRequest(String recipientPhone) {
        this.recipientPhone = recipientPhone;
    }

    public String getRecipientPhone() {
        return recipientPhone;
    }

    public void setRecipientPhone(String recipientPhone) {
        this.recipientPhone = recipientPhone;
    }
}
