package com.chatbot.service;

import com.chatbot.dto.NLPResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class NLPService {

    private static final Logger logger = LoggerFactory.getLogger(NLPService.class);

    // ── Intent keyword map ───────────────────────────────────────────────────
    private static final Map<String, List<String>> INTENT_KEYWORDS = new LinkedHashMap<>();
    private static final Map<String, String[]>     INTENT_RESPONSES = new LinkedHashMap<>();

    static {
        // GREETING
        INTENT_KEYWORDS.put("GREETING", Arrays.asList(
                "hello", "hi", "hey", "howdy", "greetings", "good morning",
                "good afternoon", "good evening", "what's up", "sup", "hola"
        ));
        INTENT_RESPONSES.put("GREETING", new String[]{
                "Hello! 👋 Welcome to the Chatbot Platform! How can I assist you today?",
                "Hi there! 😊 Great to see you! What can I help you with?",
                "Hey! I'm your AI assistant. Ask me anything!",
                "Hello! I'm ready to help. What's on your mind?"
        });

        // FAREWELL
        INTENT_KEYWORDS.put("FAREWELL", Arrays.asList(
                "bye", "goodbye", "see you", "later", "take care", "farewell",
                "good night", "ciao", "adios", "quit", "exit"
        ));
        INTENT_RESPONSES.put("FAREWELL", new String[]{
                "Goodbye! 👋 Have a wonderful day! Come back anytime.",
                "See you later! It was great chatting with you. 😊",
                "Take care! Feel free to return whenever you need help.",
                "Farewell! Wishing you a fantastic day ahead! ✨"
        });

        // FAQ – PROJECT
        INTENT_KEYWORDS.put("FAQ_PROJECT", Arrays.asList(
                "what is this project", "about this", "what does this do",
                "tell me about", "project information", "what is chatbot",
                "explain this", "purpose", "what can you do", "your features"
        ));
        INTENT_RESPONSES.put("FAQ_PROJECT", new String[]{
                "🤖 This is an Enterprise-Grade Chatbot Platform built with Java Spring Boot! " +
                "It features JWT authentication, NLP-based intent detection, conversation logging, " +
                "and a modern chat UI. Perfect for multi-domain query handling!",
                "This platform is a B.Tech Major Project showcasing: ✅ Spring Boot REST APIs, " +
                "✅ JWT Security, ✅ MySQL database, ✅ Rule-based NLP, ✅ Real-time chat interface."
        });

        // WEATHER
        INTENT_KEYWORDS.put("WEATHER", Arrays.asList(
                "weather", "temperature", "rain", "sunny", "cloudy", "forecast",
                "climate", "humidity", "wind", "storm", "snow", "hot", "cold"
        ));
        INTENT_RESPONSES.put("WEATHER", new String[]{
                "🌤️ Current weather update: It's a pleasant 28°C with partly cloudy skies. " +
                "Winds at 12 km/h from the west. Great day to go outside!",
                "☁️ Today's forecast: Morning clouds giving way to sunshine by afternoon. " +
                "High of 31°C, low of 22°C. Humidity around 65%.",
                "🌧️ Weather advisory: Light showers expected in the evening. " +
                "Temperature: 25°C. Don't forget your umbrella! ☂️"
        });

        // HELP
        INTENT_KEYWORDS.put("HELP", Arrays.asList(
                "help", "support", "assist", "guide", "how to", "tutorial",
                "stuck", "problem", "issue", "confused", "don't understand"
        ));
        INTENT_RESPONSES.put("HELP", new String[]{
                "🆘 I'm here to help! You can ask me about:\n" +
                "• 🌤️ Weather information\n• ℹ️ Project details\n" +
                "• 🤖 How this chatbot works\n• 💡 General queries\n" +
                "• 📊 Tech stack information\nWhat would you like to know?",
                "Sure! I can assist with weather updates, project FAQs, tech questions, " +
                "and general conversation. Just ask away! 😊"
        });

        // TECH STACK
        INTENT_KEYWORDS.put("TECH_STACK", Arrays.asList(
                "technology", "tech stack", "built with", "framework", "java",
                "spring boot", "mysql", "database", "backend", "frontend",
                "programming language", "tools used", "architecture"
        ));
        INTENT_RESPONSES.put("TECH_STACK", new String[]{
                "🛠️ Tech Stack:\n• Backend: Java 17 + Spring Boot 3.2\n" +
                "• Security: Spring Security + JWT\n• Database: MySQL + JPA/Hibernate\n" +
                "• Frontend: HTML5, CSS3, Vanilla JS\n• Build: Maven\n• IDE: VS Code"
        });

        // TIME / DATE
        INTENT_KEYWORDS.put("TIME_DATE", Arrays.asList(
                "time", "date", "today", "what day", "current time",
                "what time", "day is it", "year", "month"
        ));
        INTENT_RESPONSES.put("TIME_DATE", new String[]{
                "🕐 Current server time: " + new java.util.Date() + ". " +
                "Need anything else?"
        });

        // JOKES
        INTENT_KEYWORDS.put("JOKE", Arrays.asList(
                "joke", "funny", "laugh", "humor", "tell me a joke",
                "make me laugh", "comedy", "fun"
        ));
        INTENT_RESPONSES.put("JOKE", new String[]{
                "😂 Why do Java developers wear glasses? Because they don't C#!",
                "🤣 Why did the programmer quit his job? Because he didn't get arrays! (a raise)",
                "😄 How many programmers does it take to change a light bulb? None — that's a hardware problem!",
                "😆 I told my computer I needed a break. Now it won't stop sending me Kit-Kat ads!"
        });

        // THANKS
        INTENT_KEYWORDS.put("THANKS", Arrays.asList(
                "thank", "thanks", "thank you", "appreciate", "grateful",
                "awesome", "great", "wonderful", "perfect", "excellent"
        ));
        INTENT_RESPONSES.put("THANKS", new String[]{
                "You're welcome! 😊 Always happy to help!",
                "Glad I could assist! Let me know if you need anything else. 🌟",
                "Anytime! That's what I'm here for. 🤖💙"
        });

        // GENERAL FALLBACK
        INTENT_KEYWORDS.put("GENERAL", Collections.emptyList());
        INTENT_RESPONSES.put("GENERAL", new String[]{
                "🤔 That's an interesting question! I'm still learning. Could you rephrase that?",
                "Hmm, I'm not sure about that specific topic. Try asking about weather, " +
                "project info, tech stack, or just say hi!",
                "I didn't quite catch that. 😅 I can help with: weather, project FAQs, " +
                "jokes, or general chat. What would you like?",
                "Interesting! I'm a rule-based NLP bot, so I work best with clear questions. " +
                "Try: 'What is this project?' or 'Tell me a joke!' 😊"
        });
    }

    // ── Public API ───────────────────────────────────────────────────────────

    public NLPResult process(String userMessage) {
        logger.debug("Processing NLP for message: {}", userMessage);

        String normalized = normalizeText(userMessage);
        String detectedIntent = detectIntent(normalized);
        double confidence = calculateConfidence(normalized, detectedIntent);
        String response = pickResponse(detectedIntent);
        String domain = mapDomain(detectedIntent);

        NLPResult result = new NLPResult(detectedIntent, confidence, normalized, domain, response);
        logger.info("NLP Result → intent={}, confidence={:.2f}", detectedIntent, confidence);
        return result;
    }

    // ── Private helpers ──────────────────────────────────────────────────────

    private String normalizeText(String text) {
        return text.toLowerCase(Locale.ROOT).trim()
                   .replaceAll("[^a-z0-9\\s']", " ")
                   .replaceAll("\\s+", " ");
    }

    private String detectIntent(String normalized) {
        int bestScore = 0;
        String bestIntent = "GENERAL";

        for (Map.Entry<String, List<String>> entry : INTENT_KEYWORDS.entrySet()) {
            String intent = entry.getKey();
            if (intent.equals("GENERAL")) continue;

            int score = 0;
            for (String keyword : entry.getValue()) {
                if (normalized.contains(keyword)) {
                    score += keyword.split(" ").length; // multi-word keywords score higher
                }
            }
            if (score > bestScore) {
                bestScore = score;
                bestIntent = intent;
            }
        }
        return bestIntent;
    }

    private double calculateConfidence(String normalized, String intent) {
        if (intent.equals("GENERAL")) return 0.30;
        List<String> keywords = INTENT_KEYWORDS.getOrDefault(intent, Collections.emptyList());
        long matched = keywords.stream().filter(normalized::contains).count();
        double base = (double) matched / Math.max(1, keywords.size());
        return Math.min(0.95, 0.50 + base * 0.45);
    }

    private String pickResponse(String intent) {
        String[] responses = INTENT_RESPONSES.getOrDefault(intent,
                INTENT_RESPONSES.get("GENERAL"));
        int idx = new Random().nextInt(responses.length);
        return responses[idx];
    }

    private String mapDomain(String intent) {
        return switch (intent) {
            case "GREETING", "FAREWELL", "THANKS" -> "SOCIAL";
            case "WEATHER"                         -> "WEATHER";
            case "FAQ_PROJECT", "TECH_STACK"       -> "INFORMATION";
            case "HELP"                            -> "SUPPORT";
            case "JOKE"                            -> "ENTERTAINMENT";
            case "TIME_DATE"                       -> "UTILITY";
            default                                -> "GENERAL";
        };
    }
}