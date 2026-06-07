package com.sarthak.aiassistant.audit;

public final class AuditEventType {

    public static final String CHAT_REQUEST_RECEIVED = "CHAT_REQUEST_RECEIVED";
    public static final String KNOWLEDGE_DOCUMENT_LOADED = "KNOWLEDGE_DOCUMENT_LOADED";
    public static final String PROMPT_INJECTION_DETECTED = "PROMPT_INJECTION_DETECTED";
    public static final String AI_RESPONSE_GENERATED = "AI_RESPONSE_GENERATED";
    public static final String ERROR_OCCURRED = "ERROR_OCCURRED";

    private AuditEventType() {
    }
}
