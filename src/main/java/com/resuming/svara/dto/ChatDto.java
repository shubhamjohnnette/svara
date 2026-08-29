package com.resuming.svara.dto;

import java.time.LocalDateTime;
import java.util.List;

public class ChatDto {
    private String id;
    private List<UserProfileResponse> participants;
    private MessageDto lastMessage;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ChatDto() {
    }

    public ChatDto(String id, List<UserProfileResponse> participants, MessageDto lastMessage, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.participants = participants;
        this.lastMessage = lastMessage;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public List<UserProfileResponse> getParticipants() {
        return participants;
    }

    public void setParticipants(List<UserProfileResponse> participants) {
        this.participants = participants;
    }

    public MessageDto getLastMessage() {
        return lastMessage;
    }

    public void setLastMessage(MessageDto lastMessage) {
        this.lastMessage = lastMessage;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
