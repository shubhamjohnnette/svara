package com.resuming.svara.repo;

import com.resuming.svara.model.Chat;
import com.resuming.svara.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepo extends JpaRepository<Message, String> {
    List<Message> findByChatOrderByTimestampAsc(Chat chat);
    List<Message> findByChatIdOrderByTimestampAsc(String chatId);
    Message findTopByChatOrderByTimestampDesc(Chat chat);
}
