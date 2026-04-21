package com.example.demo.controller;

import com.example.demo.service.GeminiService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * ChatbotController — exposes the /chat REST endpoint.
 * Accepts both GET (simple) and POST (JSON body) requests.
 */
@RestController
@RequestMapping("/chat")
@CrossOrigin(origins = "*")
public class ChatbotController {

    private final GeminiService geminiService;

    public ChatbotController(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    /** GET /chat?message=... (used by the frontend fetch call) */
    @GetMapping
    public ResponseEntity<String> chatGet(@RequestParam String message) {
        if (message == null || message.isBlank()) {
            return ResponseEntity.badRequest().body("Message cannot be empty.");
        }
        try {
            String response = geminiService.generateResponse(message);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Internal error: " + e.getMessage());
        }
    }

    /** POST /chat with JSON body { "message": "..." } */
    @PostMapping
    public ResponseEntity<String> chatPost(@RequestBody java.util.Map<String, String> body) {
        String message = body.get("message");
        if (message == null || message.isBlank()) {
            return ResponseEntity.badRequest().body("Message cannot be empty.");
        }
        try {
            String response = geminiService.generateResponse(message);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Internal error: " + e.getMessage());
        }
    }
}
