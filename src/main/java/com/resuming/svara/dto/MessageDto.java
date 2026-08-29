package com.resuming.svara.dto;

import java.time.LocalDateTime;

public class MessageDto {
    private String id;
    private String chatId;
    private String senderPhone;
    private String senderProfilePicture;
    private String content;
    private LocalDateTime timestamp;

    public MessageDto() {
    }

    public MessageDto(String id, String chatId, String senderPhone, String senderProfilePicture, String content, LocalDateTime timestamp) {
        this.id = id;
        this.chatId = chatId;
        this.senderPhone = senderPhone;
        this.senderProfilePicture = senderProfilePicture;
        this.content = content;
        this.timestamp = timestamp;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getChatId() {
        return chatId;
    }

    public void setChatId(String chatId) {
        this.chatId = chatId;
    }

    public String getSenderPhone() {
        return senderPhone;
    }

    public void setSenderPhone(String senderPhone) {
        this.senderPhone = senderPhone;
    }

    public String getSenderProfilePicture() {
        return senderProfilePicture;
    }

    public void setSenderProfilePicture(String senderProfilePicture) {
        this.senderProfilePicture = senderProfilePicture;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
