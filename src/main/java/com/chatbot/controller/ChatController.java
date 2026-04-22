package com.chatbot.controller;

import com.chatbot.dto.ChatRequest;
import com.chatbot.dto.ChatResponse;
import com.chatbot.model.Conversation;
import com.chatbot.model.Message;
import com.chatbot.service.ChatService;
import com.chatbot.service.IntentClassificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "*")
public class ChatController {

    private static final Logger logger = LoggerFactory.getLogger(ChatController.class);

    @Autowired private ChatService chatService;
    @Autowired private IntentClassificationService intentService;

    // ── POST /api/chat/message ───────────────────────────────────────────────
    @PostMapping("/message")
    public ResponseEntity<ChatResponse> sendMessage(@RequestBody ChatRequest request,
                                                     Authentication auth) {
        String username = auth.getName();
        logger.info("Chat message from [{}]: {}", username, request.getMessage());

        if (request.getMessage() == null || request.getMessage().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(ChatResponse.error("Message cannot be empty."));
        }

        ChatResponse response = chatService.processMessage(request, username);
        return ResponseEntity.ok(response);
    }

    // ── GET /api/chat/conversations ──────────────────────────────────────────
    @GetMapping("/conversations")
    public ResponseEntity<List<Conversation>> getConversations(Authentication auth) {
        List<Conversation> conversations = chatService.getUserConversations(auth.getName());
        return ResponseEntity.ok(conversations);
    }

    // ── GET /api/chat/conversations/{id}/messages ────────────────────────────
    @GetMapping("/conversations/{id}/messages")
    public ResponseEntity<List<Message>> getMessages(@PathVariable Long id,
                                                      Authentication auth) {
        List<Message> messages = chatService.getConversationHistory(id, auth.getName());
        return ResponseEntity.ok(messages);
    }

    // ── GET /api/chat/intents ────────────────────────────────────────────────
    @GetMapping("/intents")
    public ResponseEntity<?> getIntents() {
        return ResponseEntity.ok(Map.of(
                "intents", intentService.getAllIntents(),
                "total", intentService.getAllIntents().size()
        ));
    }
}