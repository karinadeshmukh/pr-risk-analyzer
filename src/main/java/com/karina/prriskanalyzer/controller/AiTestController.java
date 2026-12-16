
package com.karina.prriskanalyzer.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiTestController {

    private final ChatClient geminiChatClient;
    private final ChatClient ollamaChatClient;

    public AiTestController(
            @Qualifier("geminiChatClient") ChatClient geminiChatClient,
            @Qualifier("ollamaChatClient") ChatClient ollamaChatClient) {

        this.geminiChatClient = geminiChatClient;
        this.ollamaChatClient = ollamaChatClient;
    }

    @PostMapping("/test/{provider}")
    public Map<String, String> testAI(
            @PathVariable String provider,
            @RequestBody Map<String, String> request) {

        String prompt = request.get("prompt");

        if (prompt == null || prompt.isBlank()) {
            throw new IllegalArgumentException("Prompt cannot be empty");
        }

        ChatClient selectedClient;

        if ("gemini".equalsIgnoreCase(provider)) {
            selectedClient = geminiChatClient;
        } else if ("ollama".equalsIgnoreCase(provider)) {
            selectedClient = ollamaChatClient;
        } else {
            throw new IllegalArgumentException(
                    "Provider must be gemini or ollama");
        }

        String response;

        try {
            response = selectedClient.prompt()
                    .user(prompt)
                    .call()
                    .content();

        } catch (Exception e) {
            e.printStackTrace();

            return Map.of(
                    "provider", provider,
                    "error", e.getClass().getSimpleName(),
                    "message", e.getMessage() == null
                            ? "Unknown error" : e.getMessage()
            );
        }

        return Map.of(
                "provider", provider,
                "response", response
        );
    }
}
