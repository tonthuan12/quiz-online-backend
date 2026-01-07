package com.quizserver.controller;

import com.quizserver.entities.ChatMessage;
import com.quizserver.repository.ChatMessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    private ChatMessageRepository repo;

    // Lưu tin nhắn
    @PostMapping("/send")
    public ChatMessage sendMessage(@RequestBody ChatMessage msg) {
        msg.setTime(LocalDateTime.now());
        return repo.save(msg);
    }

    // Lấy toàn bộ lịch sử chat
    @GetMapping("/history")
    public List<ChatMessage> getHistory() {
        return repo.findAllByOrderByTimeAsc();
    }
}
