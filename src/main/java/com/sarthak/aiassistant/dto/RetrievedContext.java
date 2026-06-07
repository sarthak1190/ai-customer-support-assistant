package com.sarthak.aiassistant.dto;

public record RetrievedContext(String context, String sourceName, int score) {

    public boolean hasContext() {
        return context != null && !context.isBlank();
    }

    public static RetrievedContext empty() {
        return new RetrievedContext("", "", 0);
    }
}
