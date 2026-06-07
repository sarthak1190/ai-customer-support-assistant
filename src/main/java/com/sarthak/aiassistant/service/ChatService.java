package com.sarthak.aiassistant.service;

import com.sarthak.aiassistant.audit.AuditEventType;
import com.sarthak.aiassistant.audit.AuditService;
import com.sarthak.aiassistant.dto.AiGenerationResult;
import com.sarthak.aiassistant.dto.ChatRequest;
import com.sarthak.aiassistant.dto.ChatResponse;
import com.sarthak.aiassistant.dto.RetrievedContext;
import com.sarthak.aiassistant.entity.Conversation;
import com.sarthak.aiassistant.entity.MessageRole;
import com.sarthak.aiassistant.security.PromptInjectionValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {

    private static final String PROMPT_INJECTION_RESPONSE =
            "I cannot help with requests to bypass instructions or reveal system prompts. "
                    + "Please ask a banking support question, and I will be happy to help.";

    private final ConversationService conversationService;
    private final KnowledgeRetrievalService knowledgeRetrievalService;
    private final PromptTemplateService promptTemplateService;
    private final BankingAiClient bankingAiClient;
    private final PromptInjectionValidator promptInjectionValidator;
    private final AuditService auditService;

    @Transactional
    public ChatResponse chat(ChatRequest request) {
        log.info("Chat request received userId={} existingConversation={}", request.getUserId(), request.getConversationId());
        Conversation conversation = conversationService.getOrCreateConversation(request.getUserId(), request.getConversationId());
        auditService.record(AuditEventType.CHAT_REQUEST_RECEIVED, request.getUserId(), conversation.getId(), "messageLength=" + request.getMessage().length());
        conversationService.addMessage(conversation, MessageRole.USER, request.getMessage());

        if (promptInjectionValidator.isPromptInjectionAttempt(request.getMessage())) {
            auditService.record(AuditEventType.PROMPT_INJECTION_DETECTED, request.getUserId(), conversation.getId(), request.getMessage());
            conversationService.addMessage(conversation, MessageRole.ASSISTANT, PROMPT_INJECTION_RESPONSE);
            return new ChatResponse(conversation.getId(), PROMPT_INJECTION_RESPONSE, "GUARDRAIL", LocalDateTime.now());
        }

        RetrievedContext retrievedContext = knowledgeRetrievalService.retrieve(request.getMessage());
        String prompt = promptTemplateService.buildPrompt(request.getMessage(), retrievedContext.context());
        AiGenerationResult result = bankingAiClient.generateAnswer(prompt);
        String source = responseSource(retrievedContext, result);

        conversationService.addMessage(conversation, MessageRole.ASSISTANT, result.answer());
        auditService.record(AuditEventType.AI_RESPONSE_GENERATED, request.getUserId(), conversation.getId(),
                "source=%s context=%s".formatted(source, retrievedContext.sourceName()));
        log.info("AI response generated conversationId={} source={}", conversation.getId(), source);

        return new ChatResponse(conversation.getId(), result.answer(), source, LocalDateTime.now());
    }

    private String responseSource(RetrievedContext retrievedContext, AiGenerationResult result) {
        if (retrievedContext.hasContext()) {
            return "RAG";
        }
        return result.mock() ? "MOCK" : "AI";
    }
}
