package com.chatbot.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NLPResult {
    private String detectedIntent;
    private Double confidenceScore;
    private String processedText;
    private String domain;
    private String response;
}