package com.chatbot.service;

import com.chatbot.dto.ChatRequest;
import com.chatbot.dto.ChatResponse;
import com.chatbot.dto.NLPResult;
import com.chatbot.model.Conversation;
import com.chatbot.model.Message;
import com.chatbot.model.User;
import com.chatbot.repository.ConversationRepository;
import com.chatbot.repository.MessageRepository;
import com.chatbot.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ChatService {

    private static final Logger logger = LoggerFactory.getLogger(ChatService.class);

    @Autowired private NLPService nlpService;
    @Autowired private ResponseGeneratorService responseGeneratorService;
    @Autowired private UserRepository userRepository;
    @Autowired private ConversationRepository conversationRepository;
    @Autowired private MessageRepository messageRepository;

    @Transactional
    public ChatResponse processMessage(ChatRequest request, String username) {
        try {
            logger.info("Processing message from user: {}", username);

            // 1. Find user
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found: " + username));

            // 2. Get or create conversation
            Conversation conversation = getOrCreateConversation(request, user);

            // 3. Save user message
            saveMessage(conversation, request.getMessage(), Message.SenderType.USER, null, null);

            // 4. Run NLP
            NLPResult nlpResult = nlpService.process(request.getMessage());
            logger.info("Intent detected: {} (confidence: {})", nlpResult.getDetectedIntent(), nlpResult.getConfidenceScore());

            // 5. Generate response
            String botResponse = responseGeneratorService.generate(nlpResult, username);

            // 6. Save bot message
            saveMessage(conversation, botResponse, Message.SenderType.BOT,
                    nlpResult.getDetectedIntent(), nlpResult.getConfidenceScore());

            // 7. Return response
            return ChatResponse.success(
                    request.getMessage(),
                    botResponse,
                    nlpResult.getDetectedIntent(),
                    nlpResult.getConfidenceScore(),
                    conversation.getId()
            );

        } catch (Exception e) {
            logger.error("Error processing chat message: {}", e.getMessage(), e);
            return ChatResponse.error("Sorry, something went wrong. Please try again.");
        }
    }

    public List<Message> getConversationHistory(Long conversationId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Conversation conversation = conversationRepository.findByIdAndUser(conversationId, user)
                .orElseThrow(() -> new RuntimeException("Conversation not found"));
        return messageRepository.findByConversationOrderByCreatedAtAsc(conversation);
    }

    public List<Conversation> getUserConversations(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return conversationRepository.findByUserOrderByUpdatedAtDesc(user);
    }

    // ── Private helpers ──────────────────────────────────────────────────────

    private Conversation getOrCreateConversation(ChatRequest request, User user) {
        if (request.getConversationId() != null) {
            return conversationRepository.findByIdAndUser(request.getConversationId(), user)
                    .orElseGet(() -> createConversation(user, request.getMessage()));
        }
        return createConversation(user, request.getMessage());
    }

    private Conversation createConversation(User user, String firstMessage) {
        Conversation conv = new Conversation();
        conv.setUser(user);
        String title = firstMessage.length() > 50
                ? firstMessage.substring(0, 50) + "..."
                : firstMessage;
        conv.setTitle(title);
        return conversationRepository.save(conv);
    }

    private void saveMessage(Conversation conversation, String content,
                              Message.SenderType senderType,
                              String intent, Double confidence) {
        Message msg = new Message();
        msg.setConversation(conversation);
        msg.setContent(content);
        msg.setSenderType(senderType);
        msg.setIntentDetected(intent);
        msg.setConfidenceScore(confidence);
        messageRepository.save(msg);
    }
}