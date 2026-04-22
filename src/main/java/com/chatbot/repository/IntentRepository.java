package com.chatbot.repository;

import com.chatbot.model.Intent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface IntentRepository extends JpaRepository<Intent, Long> {
    Optional<Intent> findByIntentName(String intentName);
}