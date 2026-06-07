package com.sarthak.aiassistant.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
@Schema(description = "Assistant answer with conversation tracking metadata.")
public class ChatResponse {

    @Schema(example = "f47ac10b-58cc-4372-a567-0e02b2c3d479")
    private String conversationId;

    @Schema(example = "The minimum salary requirement depends on card type and bank policy.")
    private String answer;

    @Schema(example = "RAG", allowableValues = {"AI", "RAG", "FAQ", "MOCK", "GUARDRAIL"})
    private String source;

    @Schema(example = "2026-06-05T10:30:00")
    private LocalDateTime timestamp;
}
