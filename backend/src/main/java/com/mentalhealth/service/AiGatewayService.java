package com.mentalhealth.service;

import java.util.List;
import java.util.Map;

/**
 * AI Gateway: unified wrapper for large language model HTTP calls.
 * Used by both AI chat and AI plan generation.
 * Automatically falls back to rule-based responses when API key is unavailable.
 */
public interface AiGatewayService {

    /**
     * Send a chat message and return the AI response.
     * @param systemPrompt system role constraint
     * @param history      conversation history (List of Map with keys: role, content)
     * @param userMessage  this turn's user input
     * @return AI reply text
     */
    String chat(String systemPrompt, List<Map<String, String>> history, String userMessage);

    /** Check if AI feature is enabled */
    boolean isEnabled();

    /** Get current model name */
    String getModel();

    /** Get daily message limit per user */
    int getDailyLimit();

    /** Get max tokens per reply (runtime effective value) */
    int getMaxToken();

    /** Get request timeout in seconds (runtime effective value) */
    int getTimeout();

    /** Get API base url (runtime effective value) */
    String getBaseUrl();

    /** Whether the real large model is actually callable (enabled + key present) */
    boolean isModelCallable();
}
