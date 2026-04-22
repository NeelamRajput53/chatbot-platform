package com.chatbot.service;

import com.chatbot.dto.NLPResult;
import org.springframework.stereotype.Service;

@Service
public class ResponseGeneratorService {

    /**
     * Given the NLP result, return the final response string.
     * Here we just return whatever the NLP engine produced,
     * but this layer lets you plug in templates, personalization, etc.
     */
    public String generate(NLPResult nlpResult, String username) {
        String base = nlpResult.getResponse();

        // Personalize greeting with username
        if ("GREETING".equals(nlpResult.getDetectedIntent()) && username != null) {
            base = base.replace("Welcome to the Chatbot Platform!",
                    "Welcome back, " + username + "!");
        }

        return base;
    }
}