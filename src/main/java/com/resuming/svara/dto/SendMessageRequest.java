package com.resuming.svara.dto;

public class SendMessageRequest {
    private String chatId;
    private String content;

    public SendMessageRequest() {
    }

    public SendMessageRequest(String chatId, String content) {
        this.chatId = chatId;
        this.content = content;
    }

    public String getChatId() {
        return chatId;
    }

    public void setChatId(String chatId) {
        this.chatId = chatId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
