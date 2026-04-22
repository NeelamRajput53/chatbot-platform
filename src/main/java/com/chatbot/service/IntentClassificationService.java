package com.chatbot.service;

import com.chatbot.model.Intent;
import com.chatbot.repository.IntentRepository;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class IntentClassificationService {

    private static final Logger logger = LoggerFactory.getLogger(IntentClassificationService.class);

    @Autowired
    private IntentRepository intentRepository;

    /**
     * Seeds default intents into the DB on startup (only if empty).
     */
    @PostConstruct
    public void seedIntents() {
        if (intentRepository.count() > 0) return;

        logger.info("Seeding default intents into database...");

        List<Intent> intents = List.of(
            intent("GREETING",     "User greeetings and hellos",
                   "hi,hello,hey,howdy,good morning",
                   "Hello! 👋 How can I help you today?", "SOCIAL"),

            intent("FAREWELL",     "User goodbye messages",
                   "bye,goodbye,see you,take care",
                   "Goodbye! Have a great day! 👋", "SOCIAL"),

            intent("FAQ_PROJECT",  "Questions about the project",
                   "what is this,tell me about,project info",
                   "This is an Enterprise Chatbot built with Java Spring Boot!", "INFORMATION"),

            intent("WEATHER",      "Weather related queries",
                   "weather,temperature,rain,forecast,sunny",
                   "Today it's 28°C with partly cloudy skies. 🌤️", "WEATHER"),

            intent("HELP",         "User needs assistance",
                   "help,support,guide,assist",
                   "I'm here to help! Ask me about weather, project info, or anything else.", "SUPPORT"),

            intent("TECH_STACK",   "Questions about technologies used",
                   "java,spring boot,mysql,technology,framework",
                   "Built with Java 17, Spring Boot 3, MySQL, and JWT security.", "INFORMATION"),

            intent("JOKE",         "User wants a joke",
                   "joke,funny,laugh,humor",
                   "Why do Java devs wear glasses? Because they don't C#! 😂", "ENTERTAINMENT"),

            intent("THANKS",       "Expressions of gratitude",
                   "thank you,thanks,appreciate,awesome",
                   "You're welcome! 😊", "SOCIAL"),

            intent("GENERAL",      "Fallback for unrecognized queries",
                   "",
                   "I'm not sure about that. Can you rephrase?", "GENERAL")
        );

        intentRepository.saveAll(intents);
        logger.info("Seeded {} intents successfully.", intents.size());
    }

    public List<Intent> getAllIntents() {
        return intentRepository.findAll();
    }

    // ── Helper ───────────────────────────────────────────────────────────────
    private Intent intent(String name, String desc, String phrases, String response, String domain) {
        Intent i = new Intent();
        i.setIntentName(name);
        i.setDescription(desc);
        i.setSamplePhrases(phrases);
        i.setResponseTemplate(response);
        i.setDomain(domain);
        return i;
    }
}