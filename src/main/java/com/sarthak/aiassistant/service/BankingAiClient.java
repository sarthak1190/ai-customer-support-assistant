package com.sarthak.aiassistant.service;

import com.sarthak.aiassistant.dto.AiGenerationResult;
import com.sarthak.aiassistant.exception.AiProviderException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class BankingAiClient {

    private final ObjectProvider<ChatModel> chatModelProvider;
    private final boolean mockFallbackEnabled;

    public BankingAiClient(
            ObjectProvider<ChatModel> chatModelProvider,
            @Value("${assistant.ai.mock-fallback-enabled:true}") boolean mockFallbackEnabled) {
        this.chatModelProvider = chatModelProvider;
        this.mockFallbackEnabled = mockFallbackEnabled;
    }

    public AiGenerationResult generateAnswer(String prompt) {
        ChatModel chatModel = chatModelProvider.getIfAvailable();
        if (chatModel == null) {
            return mockResponse();
        }

        try {
            String content = ChatClient.create(chatModel)
                    .prompt()
                    .user(prompt)
                    .call()
                    .content();
            if (content == null || content.isBlank()) {
                return new AiGenerationResult(
                        "I could not generate a reliable answer. Please contact customer support.", false);
            }
            return new AiGenerationResult(content.trim(), false);
        } catch (RuntimeException ex) {
            if (mockFallbackEnabled) {
                log.warn("Ollama call failed. Returning local mock fallback.", ex);
                return mockResponse();
            }
            throw new AiProviderException("AI provider request failed", ex);
        }
    }

    private AiGenerationResult mockResponse() {
        return new AiGenerationResult(
                "Local demo response: I do not have enough live AI/provider information in this environment. "
                        + "Please load the knowledge base and ensure Ollama is running with the specified model for real AI answers.",
                true);
    }
}
