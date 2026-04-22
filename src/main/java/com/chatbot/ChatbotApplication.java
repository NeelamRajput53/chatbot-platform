package com.chatbot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ChatbotApplication {
    public static void main(String[] args) {
        SpringApplication.run(ChatbotApplication.class, args);
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║   Chatbot Platform Started Successfully  ║");
        System.out.println("║   Backend running at: http://localhost:8080 ║");
        System.out.println("╚══════════════════════════════════════════╝");
    }
}