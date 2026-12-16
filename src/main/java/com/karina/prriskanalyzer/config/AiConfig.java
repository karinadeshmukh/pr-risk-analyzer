
package com.karina.prriskanalyzer.config;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class AiConfig {

    @Bean
    @Primary
    public ChatClient geminiChatClient(
            GoogleGenAiChatModel geminiModel) {
        return ChatClient.builder(geminiModel).build();
    }

    @Bean
    public ChatClient ollamaChatClient(
            OllamaChatModel ollamaModel) {
        return ChatClient.builder(ollamaModel).build();
    }

    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }
}
