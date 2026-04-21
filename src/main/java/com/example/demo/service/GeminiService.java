package com.example.demo.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

/**
 * GeminiService — calls the Google Gemini REST API directly.
 * Uses a student-focused system prompt to tailor all responses
 * for learners at school or college level.
 */
@Service
public class GeminiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.model:gemini-1.5-flash}")
    private String model;

    private final RestTemplate restTemplate = new RestTemplate();

    /** System-level instruction that shapes every Gemini response. */
    private static final String SYSTEM_PROMPT =
        "You are a friendly and knowledgeable study assistant for students. " +
        "Your role is to explain concepts clearly, step-by-step, using simple language. " +
        "When answering math or science questions, show your working. " +
        "For programming questions, always provide clean, commented code examples. " +
        "Encourage the student when they seem stuck, and recommend additional resources when helpful. " +
        "Keep your answers concise but complete, and use bullet points or numbered lists to improve readability.";

    /**
     * Sends a student question to Gemini and returns the AI-generated answer.
     *
     * @param userMessage the raw question from the student
     * @return the text response from Gemini
     */
    @SuppressWarnings("unchecked")
    public String generateResponse(String userMessage) {
        if (apiKey == null || apiKey.isBlank()) {
            return "⚠️ No API key configured. Please set `gemini.api.key` in application.properties.";
        }

        String url = "https://generativelanguage.googleapis.com/v1beta/models/"
                + model + ":generateContent?key=" + apiKey;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // Build request with system instruction + user turn
        Map<String, Object> requestBody = Map.of(
            "system_instruction", Map.of(
                "parts", List.of(Map.of("text", SYSTEM_PROMPT))
            ),
            "contents", List.of(
                Map.of(
                    "role", "user",
                    "parts", List.of(Map.of("text", userMessage))
                )
            ),
            "generationConfig", Map.of(
                "temperature", 0.7,
                "maxOutputTokens", 1024
            )
        );

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);
            Map<String, Object> body = response.getBody();

            if (body != null && body.containsKey("candidates")) {
                List<Map<String, Object>> candidates =
                        (List<Map<String, Object>>) body.get("candidates");
                if (!candidates.isEmpty()) {
                    Map<String, Object> content =
                            (Map<String, Object>) candidates.get(0).get("content");
                    List<Map<String, Object>> parts =
                            (List<Map<String, Object>>) content.get("parts");
                    return (String) parts.get(0).get("text");
                }
            }
            return "⚠️ No response received from Gemini.";

        } catch (Exception e) {
            return "❌ Error calling Gemini API: " + e.getMessage();
        }
    }
}
