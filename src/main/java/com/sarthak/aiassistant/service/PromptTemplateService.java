package com.sarthak.aiassistant.service;

import org.springframework.stereotype.Service;

@Service
public class PromptTemplateService {

    private static final String TEMPLATE = """
            You are a helpful banking customer support assistant.
            Answer only based on provided context when context is available.
            Do not hallucinate policies.
            If answer is not available in context, say that you do not have enough policy information and suggest contacting support.
            Keep answers concise and professional.

            User Question:
            %s

            Context:
            %s
            """;

    public String buildPrompt(String question, String context) {
        String safeContext = context == null || context.isBlank()
                ? "No internal policy context was found for this question."
                : context;
        return TEMPLATE.formatted(question, safeContext);
    }
}
