package com.resuming.svara.controller;

import com.resuming.svara.dto.*;
import com.resuming.svara.exception.UnauthorizedException;
import com.resuming.svara.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/chats")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<ChatDto>> createOrGetChat(Principal principal, @RequestBody CreateChatRequest request) {
        if (principal == null) {
            throw new UnauthorizedException("Unauthorized");
        }
        ChatDto chatDto = chatService.getOrCreateDirectChat(principal.getName(), request.getRecipientPhone());
        return ResponseEntity.ok(ApiResponse.success("Chat created or retrieved successfully", chatDto));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ChatDto>>> getUserChats(Principal principal) {
        if (principal == null) {
            throw new UnauthorizedException("Unauthorized");
        }
        List<ChatDto> chats = chatService.getUserChats(principal.getName());
        return ResponseEntity.ok(ApiResponse.success("Chats retrieved successfully", chats));
    }

    @PostMapping("/messages")
    public ResponseEntity<ApiResponse<MessageDto>> sendMessage(Principal principal, @RequestBody SendMessageRequest request) {
        if (principal == null) {
            throw new UnauthorizedException("Unauthorized");
        }
        MessageDto message = chatService.sendMessage(principal.getName(), request.getChatId(), request.getContent());
        return ResponseEntity.ok(ApiResponse.success("Message sent successfully", message));
    }

    @GetMapping("/{chatId}/messages")
    public ResponseEntity<ApiResponse<List<MessageDto>>> getChatMessages(Principal principal, @PathVariable String chatId) {
        if (principal == null) {
            throw new UnauthorizedException("Unauthorized");
        }
        List<MessageDto> messages = chatService.getChatMessages(principal.getName(), chatId);
        return ResponseEntity.ok(ApiResponse.success("Chat messages retrieved successfully", messages));
    }
}

