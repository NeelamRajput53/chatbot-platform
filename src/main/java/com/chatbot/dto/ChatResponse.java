package com.chatbot.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatResponse {
    private String userMessage;
    private String botResponse;
    private String intentDetected;
    private Double confidenceScore;
    private Long conversationId;
    private LocalDateTime timestamp;
    private boolean success;
    private String errorMessage;

    public static ChatResponse success(String userMessage, String botResponse,
                                       String intent, Double confidence, Long convId) {
        ChatResponse resp = new ChatResponse();
        resp.setUserMessage(userMessage);
        resp.setBotResponse(botResponse);
        resp.setIntentDetected(intent);
        resp.setConfidenceScore(confidence);
        resp.setConversationId(convId);
        resp.setTimestamp(LocalDateTime.now());
        resp.setSuccess(true);
        return resp;
    }

    public static ChatResponse error(String errorMessage) {
        ChatResponse resp = new ChatResponse();
        resp.setSuccess(false);
        resp.setErrorMessage(errorMessage);
        resp.setTimestamp(LocalDateTime.now());
        return resp;
    }
}