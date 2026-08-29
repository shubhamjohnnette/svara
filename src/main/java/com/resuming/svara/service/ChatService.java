package com.resuming.svara.service;

import com.resuming.svara.dto.ChatDto;
import com.resuming.svara.dto.MessageDto;
import com.resuming.svara.dto.UserProfileResponse;
import com.resuming.svara.exception.BadRequestException;
import com.resuming.svara.exception.ResourceNotFoundException;
import com.resuming.svara.exception.UnauthorizedException;
import com.resuming.svara.model.Chat;
import com.resuming.svara.model.Message;
import com.resuming.svara.model.Users;
import com.resuming.svara.repo.ChatRepo;
import com.resuming.svara.repo.MessageRepo;
import com.resuming.svara.repo.UserRepo;
import com.resuming.svara.service.crud.BaseCrudService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ChatService extends BaseCrudService<Chat, String, ChatRepo> {

    @Autowired
    private MessageRepo messageRepo;

    @Autowired
    private UserRepo userRepo;

    public ChatService(ChatRepo chatRepo) {
        super(chatRepo);
    }

    public ChatDto getOrCreateDirectChat(String currentUserPhone, String recipientPhone) {
        if (currentUserPhone == null || recipientPhone == null) {
            throw new BadRequestException("Phone numbers are required");
        }

        if (currentUserPhone.equals(recipientPhone)) {
            throw new BadRequestException("Cannot create a chat with yourself");
        }

        Users currentUser = userRepo.findByPhone(currentUserPhone);
        if (currentUser == null) {
            throw new ResourceNotFoundException("Current user not found");
        }

        Users recipientUser = userRepo.findByPhone(recipientPhone);
        if (recipientUser == null) {
            throw new ResourceNotFoundException("Recipient user not found with phone: " + recipientPhone);
        }

        Optional<Chat> existingChat = repository.findDirectChatBetweenUsers(currentUser, recipientUser);
        Chat chat;
        if (existingChat.isPresent()) {
            chat = existingChat.get();
        } else {
            chat = new Chat();
            chat.setId(UUID.randomUUID().toString());
            Set<Users> participants = new HashSet<>();
            participants.add(currentUser);
            participants.add(recipientUser);
            chat.setParticipants(participants);
            chat.setCreatedAt(LocalDateTime.now());
            chat.setUpdatedAt(LocalDateTime.now());
            repository.save(chat);
        }

        return mapToChatDto(chat);
    }

    public List<ChatDto> getUserChats(String currentUserPhone) {
        Users currentUser = userRepo.findByPhone(currentUserPhone);
        if (currentUser == null) {
            throw new ResourceNotFoundException("User not found");
        }

        List<Chat> chats = repository.findByParticipantsContainingOrderByUpdatedAtDesc(currentUser);
        return chats.stream().map(this::mapToChatDto).collect(Collectors.toList());
    }

    public MessageDto sendMessage(String currentUserPhone, String chatId, String content) {
        if (content == null || content.isBlank()) {
            throw new BadRequestException("Message content cannot be empty");
        }

        Users currentUser = userRepo.findByPhone(currentUserPhone);
        if (currentUser == null) {
            throw new ResourceNotFoundException("User not found");
        }

        Chat chat = repository.findById(chatId)
                .orElseThrow(() -> new ResourceNotFoundException("Chat not found with ID: " + chatId));

        if (!chat.getParticipants().contains(currentUser)) {
            throw new UnauthorizedException("User is not a participant in this chat");
        }

        Message message = new Message();
        message.setId(UUID.randomUUID().toString());
        message.setChat(chat);
        message.setSender(currentUser);
        message.setContent(content);
        message.setTimestamp(LocalDateTime.now());
        messageRepo.save(message);

        chat.setUpdatedAt(LocalDateTime.now());
        repository.save(chat);

        return mapToMessageDto(message);
    }

    public List<MessageDto> getChatMessages(String currentUserPhone, String chatId) {
        Users currentUser = userRepo.findByPhone(currentUserPhone);
        if (currentUser == null) {
            throw new ResourceNotFoundException("User not found");
        }

        Chat chat = repository.findById(chatId)
                .orElseThrow(() -> new ResourceNotFoundException("Chat not found with ID: " + chatId));

        if (!chat.getParticipants().contains(currentUser)) {
            throw new UnauthorizedException("User is not a participant in this chat");
        }

        List<Message> messages = messageRepo.findByChatOrderByTimestampAsc(chat);
        return messages.stream().map(this::mapToMessageDto).collect(Collectors.toList());
    }

    private ChatDto mapToChatDto(Chat chat) {
        List<UserProfileResponse> participantDtos = chat.getParticipants().stream()
                .map(u -> new UserProfileResponse(u.getId(), u.getPhone(), u.getProfilePicture()))
                .collect(Collectors.toList());

        Message lastMessage = messageRepo.findTopByChatOrderByTimestampDesc(chat);
        MessageDto lastMessageDto = lastMessage != null ? mapToMessageDto(lastMessage) : null;

        return new ChatDto(
                chat.getId(),
                participantDtos,
                lastMessageDto,
                chat.getCreatedAt(),
                chat.getUpdatedAt()
        );
    }

    private MessageDto mapToMessageDto(Message message) {
        return new MessageDto(
                message.getId(),
                message.getChat().getId(),
                message.getSender().getPhone(),
                message.getSender().getProfilePicture(),
                message.getContent(),
                message.getTimestamp()
        );
    }
}

